from pathlib import Path
import pandas as pd
from config import DATA_DIR,LABEL_COLUMN #数据目录和标签列名
def normalize_columns(df:pd.DataFrame) -> pd.DataFrame: #规范化列名
    df.columns = [col.strip() for col in df.columns] #去除列名的空格
    return df
def clean_dataframe(df:pd.DataFrame) -> pd.DataFrame: #清洗数据
    df = normalize_columns(df) 
    df = df.replace([float('inf'), float('-inf')], 0) #将无穷大和无穷小替换为0
    df=df.fillna(0) #将缺失值填充为0
    return df
def standardize_label(label:str) ->str:
    text = str(label).strip()#去除空格
    lower =text.lower() #转换为小写
    if lower in ['benign', 'normal']:
        return 'BENIGN'
    if 'ddos' in lower:
        return 'DDoS'
    if 'dos' in lower:
        return 'DoS'
    if 'portscan' in lower or 'port scan' in lower:
        return 'PortScan'
    if 'bot' in lower:
        return 'Bot'
    if 'brute force' in lower or 'patator' in lower:
        return 'Brute Force'
    if 'web attack' in lower or 'sql injection' in lower or 'xss' in lower:
        return 'Web Attack'
    if 'infiltration' in lower:
        return 'Infiltration'
    if 'heartbleed' in lower:
        return 'Heartbleed'
    return 'Attack' 
def load_all_csv_files()->pd.DataFrame:
    if not DATA_DIR.exists():
        raise FileNotFoundError(f"数据目录 {DATA_DIR} 不存在")
    csv_files=list(Path(DATA_DIR).glob('*.csv')) #获取数据目录下的所有CSV文件
    if not csv_files:
        raise FileNotFoundError(f"数据目录 {DATA_DIR} 中没有找到CSV文件")
    frames = []
    for file in csv_files:
        try:
            df=pd.read_csv(file,low_memory=False) #读取CSV文件
            df=clean_dataframe(df) #清洗数据
            if LABEL_COLUMN not in df.columns:
                continue
            frames.append(df) #将数据添加到列表中
            print(f'成功加载文件: {file.name},样本数：{len(df)}')
        except Exception as e:
            print(f'加载文件 {file.name} 时出错: {e}')
    if not frames:
        raise ValueError(f"没有成功加载任何CSV文件")
    merged =pd.concat(frames, ignore_index=True) #合并所有数据
    merged[LABEL_COLUMN] = merged[LABEL_COLUMN].apply(standardize_label) #标准化标签
    return merged
##数据加载和预处理函数
