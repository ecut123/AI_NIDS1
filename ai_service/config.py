from pathlib import Path #路径操作
BASE_DIR = Path(__file__).resolve().parent #获取当前文件所在目录
PROJECT_ROOT = BASE_DIR.parent #获取项目根目录
DATA_DIR =PROJECT_ROOT /'data'/'CIC_IDS2017' #数据目录
MODEL_DIR = BASE_DIR / 'models' #模型目录
MODEL_PATH = MODEL_DIR / 'rf_model.pkl' #模型文件路径
FEATURES_PATH = MODEL_DIR / 'features.pkl' #特征文件路径
LABEL_ENCODER_PATH = MODEL_DIR / 'label_encoder.pkl' #标签编码器文件路径
SELECTED_FEATURES =[
    'Flow Duration',#流持续时间
    'Total Fwd Packets',#总正向数据包数
    'Total Backward Packets',#总反向数据包数
    'Flow Bytes/s',#流字节率
    'Flow Packets/s',#流数据包率
]
LABEL_COLUMN = 'Label' #标签列名