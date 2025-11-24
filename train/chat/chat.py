import torch
from transformers import AutoModelForCausalLM, AutoTokenizer
from peft import PeftModel

def format_chat_input(tokenizer, history, max_length=4096):
    """
    训练时的格式构造输入：
    <|im_start|>system\n{system_message}<|im_end|>\n
    <|im_start|>user\n{用户输入}<|im_end|>\n<|im_start|>assistant\n
    <|im_start|>assistant\n{AI回复}<|im_end|>\n
    """
    im_start = tokenizer.im_start_id if hasattr(tokenizer, 'im_start_id') else tokenizer.encode("<|im_start|>")[0]
    im_end = tokenizer.im_end_id if hasattr(tokenizer, 'im_end_id') else tokenizer.encode("<|im_end|>")[0]
    nl_token = tokenizer.encode("\n")[0]

    # 初始化系统提示
    system_msg = [
        im_start,
        *tokenizer.encode("system"),
        nl_token,
        *tokenizer.encode(history[0]["value"]),
        im_end,
        nl_token
    ]

    # 构建对话历史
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

    # 截断至最大长度
    return torch.tensor([input_ids[-max_length:]]).to(model.device)

# 配置路径
model_path = "../model_hub/Tower-Babel/Babel-9B-Chat"
# lora_path = "../output/babel_9b_chat/checkpoint-1185"
# lora_path="/home/ubuntu/Downloads/output/babel_9b_chat/checkpoint-1120"
lora_path="/home/ubuntu/guet_llm/output/babel_9b_chat/checkpoint-1343"


# 加载模型和分词器
print("正在加载模型...")
tokenizer = AutoTokenizer.from_pretrained(
    model_path,
    trust_remote_code=True,
    use_fast=False
)

# 处理特殊token
if not hasattr(tokenizer, 'pad_token') or tokenizer.pad_token is None:
    tokenizer.pad_token = tokenizer.eos_token

# 加载基础模型
base_model = AutoModelForCausalLM.from_pretrained(
    model_path,
    torch_dtype=torch.bfloat16,
    device_map="auto",
    trust_remote_code=True
)

# 加载LoRA适配器
model = PeftModel.from_pretrained(base_model, lora_path)
model.eval()

# 初始化对话历史
system_message = "你是一个桂林电子科技大学的AI助手，名叫MIAICB-AI。"
history = [{"from": "system", "value": system_message}]

print("\n欢迎使用MIAICB-AI助手！输入'退出'结束对话")

do_sample=True

while True:
    try:
        # 获取用户输入
        user_input = input("\n用户：").strip()
        if user_input.lower() in ["退出", "exit", "quit"]:
            break
            
        # 更新对话历史
        history.append({"from": "user", "value": user_input})

        # 构造模型输入
        input_ids = format_chat_input(tokenizer, history)
        
        # 生成参数配置
        if do_sample:
            generate_params = {
                "inputs": input_ids,
                "max_new_tokens": 512,
                "temperature": 0.1,
                "top_p": 0.95,
                "top_k": 3,
                "repetition_penalty": 1.1,
                "do_sample": do_sample,
                "eos_token_id": tokenizer.eos_token_id,
                "pad_token_id": tokenizer.pad_token_id,
            }
        else:
            generate_params = {
                "inputs": input_ids,
                "max_new_tokens": 512,
                "repetition_penalty": 1.1,
                "do_sample": do_sample,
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
        
        # 清理回复中的特殊token
        response = full_response.split("<|im_end|>")[0].strip()
        response = response.replace("<|im_start|>", "").replace("<|im_end|>", "").strip()

        # 更新对话历史
        history.append({"from": "assistant", "value": response})
        
        # 保持最多5轮对话
        if len(history) > 11:  # system + 5轮对话
            history = [history[0]] + history[-10:]

        print(f"\n助手：{response}")

    except KeyboardInterrupt:
        break
    except Exception as e:
        print(f"发生错误：{str(e)}")
        break

print("\n感谢使用！")