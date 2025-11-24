# 分布式训练环境配置
export NCCL_P2P_DISABLE=1
export NCCL_IB_DISABLE=1
export CUDA_VISIBLE_DEVICES=4,5,6,7

# 启动分布式训练
torchrun \
--nproc_per_node=4 \
--nnodes=1 \
--node_rank=0 \
--master_addr=localhost \
--master_port=6601 \
../finetune_babel_9b_chat.py \
--model_name_or_path "../model_hub/models--Tower-Babel--Babel-9B-Chat" \
--data_path "../data/train.json" \
--bf16 True \
--output_dir "../output/babel_9b_chat" \
--num_train_epochs 30 \
--per_device_train_batch_size 1 \
--gradient_accumulation_steps 8 \
--evaluation_strategy "no" \
--save_strategy "steps" \
--save_steps 5 \
--save_total_limit 1 \
--learning_rate 1e-5 \
--weight_decay 0.1 \
--adam_beta2 0.95 \
--warmup_ratio 0.01 \
--lr_scheduler_type "cosine" \
--logging_steps 1 \
--report_to "none" \
--model_max_length 4096 \
--gradient_checkpointing True \
--lazy_preprocess True \
--deepspeed "../config/ds_config_babel_9b_chat.json" \
--use_lora