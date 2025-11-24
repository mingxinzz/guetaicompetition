import torch
import streamlit as st
from transformers import (
    AutoModelForCausalLM,
    AutoTokenizer,
    get_linear_schedule_with_warmup
)
from peft import PeftModel, LoraConfig, TaskType, get_peft_model
from torch.optim import AdamW
from datetime import datetime
import json
import os
from transformers.trainer_pt_utils import LabelSmoother
from peft import prepare_model_for_kbit_training  # 添加这行导入
from accelerate import infer_auto_device_map, dispatch_model

IGNORE_TOKEN_ID = LabelSmoother.ignore_index
# 常量配置
MODEL_PATH = "../model_hub/Tower-Babel/Babel-9B-Chat"
LORA_PATH = "/home/ubuntu/guet_llm/output/babel_9b_chat"
TRAINING_CONFIG = {
    "lora_rank": 8,
    "learning_rate": 1e-5,
    "batch_size": 1,
    "grad_accum_steps": 4,
    "max_seq_length": 1024
}

def format_chat_input(tokenizer, history, max_length=4096):
    """格式化对话历史为模型输入"""
    im_start = tokenizer.im_start_id if hasattr(tokenizer, 'im_start_id') else tokenizer.encode("<|im_start|>")[0]
    im_end = tokenizer.im_end_id if hasattr(tokenizer, 'im_end_id') else tokenizer.encode("<|im_end|>")[0]
    nl_token = tokenizer.encode("\n")[0]

    # 系统消息
    system_msg = [
        im_start,
        *tokenizer.encode("system"),
        nl_token,
        *tokenizer.encode(history[0]["value"]),
        im_end,
        nl_token
    ]

    input_ids = system_msg.copy()
    for msg in history[1:]:
        if msg["from"] == "user":
            user_msg = [
                im_start,
                *tokenizer.encode("user"),
                nl_token,
                *tokenizer.encode(msg["value"]),
                im_end,
                nl_token,
                im_start,
                *tokenizer.encode("assistant"),
                nl_token
            ]
            input_ids += user_msg
        elif msg["from"] == "assistant":
            assistant_msg = [
                *tokenizer.encode(msg["value"]),
                im_end,
                nl_token
            ]
            input_ids += assistant_msg

    return torch.tensor([input_ids[-max_length:]], device=model.device)

@st.cache_resource
def initialize_system():
    """初始化模型和相关组件"""
    # 加载分词器
    tokenizer = AutoTokenizer.from_pretrained(
        MODEL_PATH,
        trust_remote_code=True,
        use_fast=False
    )
    
    # 处理特殊token
    if not hasattr(tokenizer, 'pad_token') or tokenizer.pad_token is None:
        tokenizer.pad_token = tokenizer.eos_token

    # 新增常量配置
    OFFLOAD_DIR = "./model_offload"
    os.makedirs(OFFLOAD_DIR, exist_ok=True)

    # 关键修改1：更正量化参数名称
    QUANT_CONFIG = {
        "load_in_4bit":True,
        "bnb_4bit_compute_dtype":torch.float16,
        "bnb_4bit_quant_type":"nf4",
        "bnb_4bit_use_double_quant":False,
        "llm_int8_enable_fp32_cpu_offload": True,
        # load_in_8bit_fp32_cpu_offload: True,
        "device_map": "auto",
        "offload_folder": OFFLOAD_DIR,
        "torch_dtype": torch.float16,
    }
        # quantization_config = BitsAndBytesConfig(
        #     load_in_4bit=True,
        #     bnb_4bit_compute_dtype=compute_dtype,
        #     bnb_4bit_quant_type="nf4",
        #     bnb_4bit_use_double_quant=False,
        # )
    # 加载基础模型
    base_model = AutoModelForCausalLM.from_pretrained(
        MODEL_PATH,
        **QUANT_CONFIG,
        trust_remote_code=True
    )

    # 关键修改2：调整设备映射策略
    device_map = infer_auto_device_map(
        base_model,
        no_split_module_classes=base_model._no_split_modules,
        max_memory={
            0: "15GiB",  # 增加GPU显存分配
            "cpu": "40GiB"  # 增加系统内存分配
        },
        dtype="float16"
    )
    
    # 关键修改3：确保正确调度模型
    base_model = dispatch_model(
        base_model,
        device_map=device_map,
        offload_dir=OFFLOAD_DIR,
        offload_buffers=True,
        force_hooks=True  # 确保挂钩正确应用
    )

    # 修改LoRA配置
    peft_config = LoraConfig(
        task_type=TaskType.CAUSAL_LM,
        inference_mode=False,
        r=TRAINING_CONFIG["lora_rank"],
        lora_alpha=16,
        lora_dropout=0.05,
        target_modules=[
            'gate_proj', 'down_proj', 'up_proj',
            'k_proj', 'q_proj', 'v_proj', 'o_proj'
        ],
        bias="none",
        modules_to_save=["embed_tokens", "lm_head"]
    )

    # 修改适配器加载逻辑
    if os.path.exists(LORA_PATH):
        base_model = prepare_model_for_kbit_training(
            base_model,
            use_gradient_checkpointing=True
        )
        model = PeftModel.from_pretrained(
            base_model,
            LORA_PATH,
            device_map=device_map,  # 继承相同设备映射
            offload_folder=OFFLOAD_DIR
        )
    else:
        base_model = prepare_model_for_kbit_training(base_model)
        model = get_peft_model(base_model, peft_config)

    # 打印调试信息
    print("\n" + "="*50)
    print("设备映射分布：")
    for name, device in model.hf_device_map.items():
        print(f"{name.ljust(45)} -> {device}")
    
    return model, tokenizer

def prepare_training_data(corrections, tokenizer):
    """准备训练数据"""
    train_data = []
    for correction in corrections:
        # 构造对话历史部分
        history = correction["original_history"]
        history_ids = format_chat_input(tokenizer, history, TRAINING_CONFIG["max_seq_length"]).to(model.device)
        
        # 处理目标输出
        target_text = correction["human_correction"]
        target_ids = tokenizer.encode(
            target_text,
            add_special_tokens=False,
            truncation=True,
            max_length=TRAINING_CONFIG["max_seq_length"]
        )
        target_ids = torch.tensor(target_ids, device=model.device)
        
        # 拼接对话历史和目标文本，形成完整的输入序列
        full_input_ids = torch.cat([history_ids[0], target_ids])
        
        # 构造labels：对话历史部分设为IGNORE_TOKEN_ID，目标文本部分为实际token id
        history_labels = torch.full_like(history_ids[0], IGNORE_TOKEN_ID, device=model.device)
        full_labels = torch.cat([history_labels, target_ids])
        
        # 创建attention_mask，与full_input_ids长度相同
        attention_mask = torch.ones_like(full_input_ids, device=model.device)
        
        assert full_input_ids.dtype == torch.long, "输入数据类型应为torch.long"
        assert full_labels.dtype == torch.long, "标签数据类型应为torch.long"
        assert attention_mask.dtype == torch.long, "注意力掩码数据类型应为torch.long"
        
        # 添加设备验证
        assert full_input_ids.device == model.device, "输入数据设备不一致"
        assert full_labels.device == model.device, "标签数据设备不一致"

        train_data.append({
            "input_ids": full_input_ids,
            "labels": full_labels,
            "attention_mask": attention_mask
        })
    return train_data

def online_training(model, corrections, tokenizer):
    """在线训练函数"""
    # 确保模型进入训练模式
    model.train()
    
    # 检查可训练参数
    trainable_params = [p for p in model.parameters() if p.requires_grad]
    if len(trainable_params) == 0:
        raise RuntimeError("没有检测到可训练参数，请检查LoRA配置！")

    # 准备训练数据
    train_data = prepare_training_data(corrections, tokenizer)
    
    # 配置优化器
    optimizer = AdamW(trainable_params, lr=TRAINING_CONFIG["learning_rate"])  # 仅优化可训练参数
    scheduler = get_linear_schedule_with_warmup(
        optimizer,
        num_warmup_steps=10,
        num_training_steps=len(train_data)
    )

    # 训练循环
    total_loss = 0
    for step, batch in enumerate(train_data):
        # 确保梯度计算开启
        torch.set_grad_enabled(True)
        
        # 转移数据到GPU并添加batch维度
        inputs = {
            "input_ids": batch["input_ids"].unsqueeze(0).to(model.device),
            "labels": batch["labels"].unsqueeze(0).to(model.device),
            "attention_mask": batch["attention_mask"].unsqueeze(0).to(model.device)
        }

        # 前向传播
        outputs = model(**inputs)
        loss = outputs.loss
        
        # 检查loss梯度
        if not loss.requires_grad:
            raise RuntimeError("Loss tensor没有梯度信息，请检查：\n"
                             "1. 模型参数是否可训练\n"
                             "2. 输入数据是否与模型在同一设备\n"
                             "3. 是否在训练模式下运行")

        # 反向传播
        loss.backward()
        total_loss += loss.item()

        # 梯度累积
        if (step + 1) % TRAINING_CONFIG["grad_accum_steps"] == 0:
            optimizer.step()
            scheduler.step()
            optimizer.zero_grad()

    # 保存适配器
    model.save_pretrained(LORA_PATH)
    model.eval()
    return total_loss / len(train_data)

# Streamlit应用界面
st.set_page_config(
    page_title="MIAICB-AI 助手 (在线学习版)",
    page_icon="🤖",
    layout="centered"
)

# 初始化会话状态
if "history" not in st.session_state:
    st.session_state.history = [{"from": "system", "value": "你是一个桂林电子科技大学的AI助手，名叫MIAICB-AI。"}]

if "corrections" not in st.session_state:
    st.session_state.corrections = []

if "training_queue" not in st.session_state:
    st.session_state.training_queue = []

# 加载模型
model, tokenizer = initialize_system()

# 侧边栏控制面板
with st.sidebar:
    st.header("在线学习控制")
    
    # 训练触发按钮
    if st.button("立即执行在线学习"):
        if len(st.session_state.training_queue) > 0:
            with st.spinner(f"正在训练（当前队列：{len(st.session_state.training_queue)}条）..."):
                try:
                    loss = online_training(model, st.session_state.training_queue, tokenizer)
                    st.session_state.training_queue = []
                    st.success(f"训练完成！平均损失：{loss:.4f}")
                except Exception as e:
                    st.error(f"训练失败：{str(e)}")
        else:
            st.warning("训练队列为空")
    
    # 数据管理
    st.subheader("数据管理")
    if st.button("导出当前队列"):
        if st.session_state.training_queue:
            timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
            with open(f"training_queue_{timestamp}.json", "w") as f:
                json.dump(st.session_state.training_queue, f)
            st.success("已导出训练队列")
    
    # 训练状态监控
    st.subheader("训练状态")
    st.write(f"当前训练队列：{len(st.session_state.training_queue)}条")
    st.write(f"历史纠正次数：{len(st.session_state.corrections)}次")

# 显示历史记录
for idx, msg in enumerate(st.session_state.history[1:]):
    role = "user" if msg["from"] == "user" else "assistant"
    with st.chat_message(role):
        st.markdown(msg["value"])
        
        if msg["from"] == "assistant":
            unique_key = f"correction_{idx}"
            
            # 纠正界面
            with st.expander("✏️ 纠正回复"):
                corrected = st.text_area(
                    "修改回复内容：",
                    value=msg["value"],
                    key=f"edit_{unique_key}",
                    height=150
                )
                
                if st.button("提交纠正", key=f"save_{unique_key}"):
                    if corrected.strip() != msg["value"]:
                        # 记录纠正数据
                        correction_record = {
                            "timestamp": datetime.now().isoformat(),
                            "original_history": st.session_state.history[:idx+2],
                            "llm_response": msg["value"],
                            "human_correction": corrected
                        }
                        st.session_state.corrections.append(correction_record)
                        st.session_state.training_queue.append(correction_record)
                        
                        # 更新对话历史
                        st.session_state.history[idx+1]["value"] = corrected
                        # st.experimental_rerun()
                        st.rerun()

# 用户输入处理
if prompt := st.chat_input("请输入您的问题..."):
    # 添加用户消息
    st.session_state.history.append({"from": "user", "value": prompt})
    
    # 显示用户消息
    with st.chat_message("user"):
        st.markdown(prompt)
    
    # 生成回复
    with st.chat_message("assistant"):
        with st.spinner("正在生成回复..."):
            try:
                # 构造输入
                input_ids = format_chat_input(tokenizer, st.session_state.history).to(model.device)
                
                # 生成参数
                generate_params = {
                    "inputs": input_ids,
                    "max_new_tokens": 512,
                    "temperature": 0.7,
                    "top_p": 0.9,
                    "top_k": 50,
                    "repetition_penalty": 1.1,
                    "do_sample": True,
                    "eos_token_id": tokenizer.eos_token_id,
                    "pad_token_id": tokenizer.pad_token_id,
                }

                # 生成回复
                with torch.inference_mode():
                    outputs = model.generate(**generate_params)
                
                # 解码回复
                response_start = input_ids.shape[1]
                full_response = tokenizer.decode(
                    outputs[0][response_start:], 
                    skip_special_tokens=False
                )
                
                # 清理回复
                response = full_response.split("<|im_end|>")[0].strip()
                response = response.replace("<|im_start|>", "").replace("<|im_end|>", "").strip()

                # 更新历史记录
                st.session_state.history.append({"from": "assistant", "value": response})
                
                # 保持最多5轮对话
                if len(st.session_state.history) > 11:
                    st.session_state.history = [st.session_state.history[0]] + st.session_state.history[-10:]

                # 显示回复
                st.markdown(response)

            except Exception as e:
                st.error(f"生成回复时出错：{str(e)}")