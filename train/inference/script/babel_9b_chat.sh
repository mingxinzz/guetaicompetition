# 基础模型推理
# python inference.py \
#   --base-model "../model_hub/models--Tower-Babel--Babel-9B-Chat" \
#   --max-new-tokens 512 \
#   --do-sample \
#   --temperature 0.7

# 使用LoRA微调后的模型
python ../inference_babel_9b_chat.py \
  --base-model "../../model_hub/models--Tower-Babel--Babel-9B-Chat" \
  --lora-weights "../../output/babel_9b_chat" \
  --use-lora \
  --load-in-4bit \
  --max-new-tokens 1024