import torch
import streamlit as st
from transformers import AutoModelForCausalLM, AutoTokenizer
from peft import PeftModel

def format_chat_input(tokenizer, history, max_length=4096):
    im_start = tokenizer.im_start_id if hasattr(tokenizer, 'im_start_id') else tokenizer.encode("<|im_start|>")[0]
    im_end = tokenizer.im_end_id if hasattr(tokenizer, 'im_end_id') else tokenizer.encode("<|im_end|>")[0]
    nl_token = tokenizer.encode("\n")[0]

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

    return torch.tensor([input_ids[-max_length:]]).to(model.device)

@st.cache_resource
def load_model():
    model_path = "../model_hub/Tower-Babel/Babel-9B-Chat"
    lora_path = "/home/ubuntu/guet_llm/output/babel_9b_chat"

    tokenizer = AutoTokenizer.from_pretrained(
        model_path,
        trust_remote_code=True,
        use_fast=False
    )

    if not hasattr(tokenizer, 'pad_token') or tokenizer.pad_token is None:
        tokenizer.pad_token = tokenizer.eos_token

    base_model = AutoModelForCausalLM.from_pretrained(
        model_path,
        torch_dtype=torch.bfloat16,
        device_map="auto",
        trust_remote_code=True
    )

    model = PeftModel.from_pretrained(base_model, lora_path)
    model.eval()
    return model, tokenizer

# 页面配置
st.set_page_config(
    page_title="MIAICB-AI 助手",
    page_icon="🤖",
    layout="centered"
)

# 初始化会话状态
if "history" not in st.session_state:
    st.session_state.history = [{"from": "system", "value": "你是一个桂林电子科技大学的AI助手，名叫MIAICB-AI。"}]

if "params" not in st.session_state:
    st.session_state.params = {
        "temperature": 0.7,
        "top_p": 0.9,
        "top_k": 50,
        "max_new_tokens": 512
    }

# 侧边栏参数设置
with st.sidebar:
    st.header("生成参数设置")
    st.session_state.params["temperature"] = st.slider(
        "Temperature", 0.0, 2.0, 0.3, step=0.05,
        help="控制随机性，值越大输出越随机"
    )
    st.session_state.params["top_p"] = st.slider(
        "Top-p", 0.0, 1.0, 0.9, step=0.05,
        help="核采样概率阈值"
    )
    st.session_state.params["top_k"] = st.slider(
        "Top-k", 1, 100, 50, step=1,
        help="保留的最高概率词元数"
    )
    st.session_state.params["max_new_tokens"] = st.slider(
        "最大生成长度", 128, 2048, 512, step=64,
        help="生成回复的最大长度"
    )

# 加载模型
model, tokenizer = load_model()

# 显示历史记录
for msg in st.session_state.history[1:]:
    role = "user" if msg["from"] == "user" else "assistant"
    with st.chat_message(role):
        st.markdown(msg["value"])

# 用户输入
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
                input_ids = format_chat_input(tokenizer, st.session_state.history)
                
                # 生成参数
                generate_params = {
                    "inputs": input_ids,
                    "max_new_tokens": st.session_state.params["max_new_tokens"],
                    "temperature": st.session_state.params["temperature"],
                    "top_p": st.session_state.params["top_p"],
                    "top_k": st.session_state.params["top_k"],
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