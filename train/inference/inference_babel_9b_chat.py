import torch
from transformers import (
    AutoTokenizer,
    AutoModelForCausalLM,
    BitsAndBytesConfig,
    StoppingCriteria,
    StoppingCriteriaList
)
from peft import PeftModel
import argparse

class StopOnTokens(StoppingCriteria):
    def __init__(self, stop_token_ids):
        self.stop_token_ids = stop_token_ids

    def __call__(self, input_ids: torch.LongTensor, scores: torch.FloatTensor, **kwargs) -> bool:
        for stop_id in self.stop_token_ids:
            if input_ids[0][-1] == stop_id:
                return True
        return False

class BabelChatInference:
    def __init__(self, args):
        self.device = "cuda" if torch.cuda.is_available() else "cpu"
        self.args = args
        self._load_model()
        self._prepare_stopping_criteria()

    def _load_model(self):
        # 量化配置（需与训练时一致）
        bnb_config = BitsAndBytesConfig(
            load_in_4bit=True,
            bnb_4bit_use_double_quant=True,
            bnb_4bit_quant_type="nf4",
            bnb_4bit_compute_dtype=torch.bfloat16
        ) if self.args.load_in_4bit else None

        # 加载基础模型
        self.tokenizer = AutoTokenizer.from_pretrained(
            self.args.base_model,
            trust_remote_code=True,
            use_fast=True
        )
        
        # 特殊token处理
        if self.tokenizer.pad_token is None:
            self.tokenizer.pad_token = self.tokenizer.eos_token

        self.model = AutoModelForCausalLM.from_pretrained(
            self.args.base_model,
            quantization_config=bnb_config,
            device_map="auto",
            trust_remote_code=True
        )

        # 合并LoRA权重（如果使用Lora）
        if self.args.use_lora:
            self.model = PeftModel.from_pretrained(
                self.model,
                self.args.lora_weights,
                torch_dtype=torch.bfloat16
            )
            self.model = self.model.merge_and_unload()

        self.model.eval()

    def _prepare_stopping_criteria(self):
        stop_token_ids = [
            self.tokenizer.convert_tokens_to_ids("<|im_end|>"),
            self.tokenizer.eos_token_id,
            self.tokenizer.pad_token_id
        ]
        self.stopping_criteria = StoppingCriteriaList([StopOnTokens(stop_token_ids)])

    def format_history(self, history):
        """将对话历史转换为模型需要的格式"""
        formatted = []
        for turn in history:
            role = "user" if turn["is_user"] else "assistant"
            formatted.append({"role": role, "content": turn["content"]})
        return formatted

    def generate(self, input_text, history=None, **kwargs):
        # 处理对话历史
        history = history or []
        messages = self.format_history(history + [{"is_user": True, "content": input_text}])
        
        # 应用对话模板
        prompt = self.tokenizer.apply_chat_template(
            messages,
            tokenize=False,
            add_generation_prompt=True
        )

        # 编码输入
        inputs = self.tokenizer(
            prompt,
            return_tensors="pt",
            max_length=self.args.max_length,
            truncation=True,
            padding=True
        ).to(self.device)

        # 生成参数
        gen_kwargs = {
            "input_ids": inputs.input_ids,
            "attention_mask": inputs.attention_mask,
            "stopping_criteria": self.stopping_criteria,
            "max_new_tokens": self.args.max_new_tokens,
            "temperature": self.args.temperature,
            "top_p": self.args.top_p,
            "top_k": self.args.top_k,
            "repetition_penalty": self.args.repetition_penalty,
            "do_sample": self.args.do_sample,
            "num_beams": self.args.num_beams,
            **kwargs
        }

        # 执行生成
        with torch.inference_mode():
            outputs = self.model.generate(**gen_kwargs)

        # 解码输出
        response = self.tokenizer.decode(
            outputs[0][len(inputs.input_ids[0]):], 
            skip_special_tokens=True
        )

        # 更新历史记录
        new_history = history + [
            {"is_user": True, "content": input_text},
            {"is_user": False, "content": response}
        ]
        
        return response, new_history

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--base-model", type=str, required=True,
                        help="基础模型路径")
    parser.add_argument("--lora-weights", type=str,
                        help="LoRA权重路径（如果使用）")
    parser.add_argument("--use-lora", action="store_true",
                        help="是否使用LoRA权重")
    parser.add_argument("--load-in-4bit", action="store_true",
                        help="使用4bit量化加载模型")
    parser.add_argument("--max-length", type=int, default=4096,
                        help="最大输入长度")
    parser.add_argument("--max-new-tokens", type=int, default=512,
                        help="最大生成长度")
    parser.add_argument("--temperature", type=float, default=0.7,
                        help="采样温度")
    parser.add_argument("--top-p", type=float, default=0.9,
                        help="Top-p采样参数")
    parser.add_argument("--top-k", type=int, default=50,
                        help="Top-k采样参数")
    parser.add_argument("--repetition-penalty", type=float, default=1.1,
                        help="重复惩罚系数")
    parser.add_argument("--do-sample", action="store_true",
                        help="使用采样策略")
    parser.add_argument("--num-beams", type=int, default=1,
                        help="集束搜索的beam数量")
    args = parser.parse_args()

    # 初始化推理引擎
    chat_engine = BabelChatInference(args)
    
    # 交互式对话循环
    history = []
    print("输入 'exit' 结束对话")
    while True:
        try:
            user_input = input("用户: ")
            if user_input.lower() == 'exit':
                break
                
            response, history = chat_engine.generate(user_input, history)
            print(f"助手: {response}")
            print("-" * 50)
            
        except KeyboardInterrupt:
            break