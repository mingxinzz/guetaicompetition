import torch
from transformers import AutoTokenizer, AutoModelForCausalLM, StoppingCriteria, StoppingCriteriaList
from peft import PeftModel
from typing import List, Dict

class BabelChatBot:
    def __init__(self, 
                 model_path: str,
                 lora_path: str = None,
                 device: str = "cuda",
                 max_history: int = 6,
                 **generation_kwargs):
        """
        初始化聊天机器人
        :param model_path: 基础模型路径
        :param lora_path: LoRA适配器路径（可选）
        :param device: 运行设备
        :param max_history: 最大对话轮次
        :param generation_kwargs: 生成参数
        """
        self.device = device
        self.max_history = max_history
        self.generation_config = {
            "max_new_tokens": 512,
            "temperature": 0.7,
            "top_p": 0.9,
            "repetition_penalty": 1.1,
            **generation_kwargs
        }
        
        # 初始化模型
        self.tokenizer = AutoTokenizer.from_pretrained(
            model_path,
            trust_remote_code=True,
            use_fast=False
        )


        self.tokenizer.chat_template = """{% for message in messages %}
        {% if message.role == 'system' %}<|im_start|>system\n
        {{ message.content }}<|im_end|>\n{% elif message.role == 'user' %}<|im_start|>user\n
        {{ message.content }}<|im_end|>\n{% elif message.role == 'assistant' %}<|im_start|>assistant\n
        {{ message.content }}<|im_end|>\n{% endif %}{% endfor %}{% if add_generation_prompt %}<|im_start|>assistant\n{% endif %}
        """


        # 处理特殊token
        if self.tokenizer.pad_token is None:
            self.tokenizer.pad_token = self.tokenizer.eos_token
            
        self.model = AutoModelForCausalLM.from_pretrained(
            model_path,
            trust_remote_code=True,
            torch_dtype=torch.bfloat16,  # 添加精度类型
            device_map="auto" if device == "cuda" else None
        ).eval()  # 设置为评估模式

        # 确保模型在正确的设备上
        if device == "cuda":
            self.model.cuda()
        else:
            self.model.cpu()

        # 加载LoRA权重
        if lora_path:
            self.model = PeftModel.from_pretrained(self.model, lora_path)
            self.model = self.model.merge_and_unload()
            # 合并后再次确保设备正确
            self.model.to(device)

        # 初始化对话历史
        self.reset_chat()
        
        # 停止准则
        self.stopping_criteria = self._prepare_stopping_criteria()
    
    def _prepare_stopping_criteria(self):
        class StopOnTokens(StoppingCriteria):
            def __init__(self, tokenizer):
                self.stop_ids = [
                    tokenizer.eos_token_id,
                    tokenizer.convert_tokens_to_ids("<|im_end|>")
                ]
                
            def __call__(self, input_ids: torch.LongTensor, scores: torch.FloatTensor, **kwargs) -> bool:
                return input_ids[0][-1] in self.stop_ids
                
        return StoppingCriteriaList([StopOnTokens(self.tokenizer)])
    
    def _build_prompt(self, query: str) -> str:
        """构建符合模型要求的对话模板"""
        # 添加最新查询
        self.history.append({"role": "user", "content": query})
        
        # 保持历史长度
        if len(self.history) > self.max_history * 2:
            self.history = self.history[-self.max_history*2:]
        
        # 应用模板
        return self.tokenizer.apply_chat_template(
            self.history,
            tokenize=False,
            add_generation_prompt=True
        )
    
    def reset_chat(self):
        """重置对话历史"""
        self.history: List[Dict[str, str]] = []
    
    def chat(self, query: str, **kwargs) -> str:
        """
        执行单轮对话
        :param query: 用户输入
        :param kwargs: 可覆盖默认生成参数
        :return: 模型回复
        """
        # 构建完整prompt
        full_prompt = self._build_prompt(query)
        
        # 编码输入
        inputs = self.tokenizer(
            full_prompt,
            return_tensors="pt",
            max_length=4096,
            truncation=True
        ).to(self.model.device)  # 直接使用模型所在的设备
        
        # 合并生成参数
        gen_kwargs = {
            **self.generation_config,
            **kwargs,
            "stopping_criteria": self.stopping_criteria
        }
        
        # 生成回复
        with torch.inference_mode():
            outputs = self.model.generate(
                input_ids=inputs.input_ids,
                attention_mask=inputs.attention_mask,
                **gen_kwargs
            )
        
        # 解码回复
        response = self.tokenizer.decode(
            outputs[0][inputs.input_ids.shape[1]:],
            skip_special_tokens=True
        )
        
        # 更新历史
        self.history.append({"role": "assistant", "content": response})
        
        return response

if __name__ == "__main__":
    # 初始化
    bot = BabelChatBot(
        model_path="../model_hub/Tower-Babel/Babel-9B-Chat",
        lora_path="/home/ubuntu/guet_llm/output/babel_9b_chat/checkpoint-1185",
        max_history=4,
        temperature=0.8,
        max_new_tokens=1024
    )
    
    print("开始对话（输入 'reset' 清空历史，'exit' 退出）")
    while True:
        try:
            query = input("用户: ")
            if query.lower() == 'exit':
                break
            if query.lower() == 'reset':
                bot.reset_chat()
                print("对话历史已重置")
                continue
                
            response = bot.chat(query)[:-10]
            
            print(f"助手: {response}\n")
            
        except KeyboardInterrupt:
            break


