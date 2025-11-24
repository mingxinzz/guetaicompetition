import torch
torch.cuda.empty_cache()
print(f"Free memory: {torch.cuda.mem_get_info()[0]/1024**3:.2f}GB")

from pynvml import *
nvmlInit()
handle = nvmlDeviceGetHandleByIndex(0)
info = nvmlDeviceGetMemoryInfo(handle)
print(f"Used memory: {info.used/1024**3:.2f}GB")

