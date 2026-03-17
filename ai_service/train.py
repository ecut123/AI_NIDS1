import os #文件和目录操作
import joblib #模型保存和加载
import pandas as pd #数据处理
from sklearn.ensemble import RandomForestClassifier#随机森林分类器
from sklearn.model_selection import train_test_split #数据集划分
from sklearn.preprocessing import LabelEncoder#标签编码器
from sklearn.metrics import classification_report, accuracy_score#评估指标
from config import MODEL_DIR, MODEL_PATH, FEATURES_PATH, LABEL_ENCODER_PATH, SELECTED_FEATURES, LABEL_COLUMN#配置项
from utils import load_all_csv_files


def main():
    os.makedirs(MODEL_DIR, exist_ok=True)#确保模型目录存在

    print('开始加载 CIC_IDS2017 数据集...')
    df = load_all_csv_files()

    missing_features = [f for f in SELECTED_FEATURES if f not in df.columns]#检查是否缺少特征列
    if missing_features:
        raise ValueError(f'数据集中缺少特征列: {missing_features}')

    df = df[SELECTED_FEATURES + [LABEL_COLUMN]].copy()
    df = df.replace([float('inf'), float('-inf')], 0).fillna(0)

    # 为了避免类别太稀疏导致训练不稳定，可保留主要类别
    keep_labels = ['BENIGN', 'DDoS', 'DoS', 'PortScan', 'Bot', 'Brute Force', 'Web Attack', 'Infiltration']
    df = df[df[LABEL_COLUMN].isin(keep_labels)].copy()

    X = df[SELECTED_FEATURES]
    y_text = df[LABEL_COLUMN]

    encoder = LabelEncoder()
    y = encoder.fit_transform(y_text)

    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.2, random_state=42, stratify=y
    )

    model = RandomForestClassifier(
        n_estimators=150,
        max_depth=18,
        random_state=42,
        n_jobs=-1,
        class_weight='balanced_subsample'
    )

    print('开始训练模型...')
    model.fit(X_train, y_train)

    y_pred = model.predict(X_test)
    acc = accuracy_score(y_test, y_pred)
    print(f'准确率: {acc:.4f}')
    print(classification_report(y_test, y_pred, target_names=encoder.classes_))

    joblib.dump(model, MODEL_PATH)
    joblib.dump(SELECTED_FEATURES, FEATURES_PATH)
    joblib.dump(encoder, LABEL_ENCODER_PATH)

    print(f'模型已保存: {MODEL_PATH}')
    print(f'特征列表已保存: {FEATURES_PATH}')
    print(f'标签编码器已保存: {LABEL_ENCODER_PATH}')


if __name__ == '__main__':
    main()