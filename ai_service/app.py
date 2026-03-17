import os
from typing import Any, Dict, List

import joblib
import numpy as np
import pandas as pd
from fastapi import FastAPI, File, HTTPException, UploadFile
from pydantic import BaseModel

from config import FEATURES_PATH, LABEL_ENCODER_PATH, MODEL_PATH

app = FastAPI(title="AI NIDS API")
model = None
feature_names = None
label_encoder = None


class PredictInput(BaseModel):
    features: Dict[str, Any]


@app.on_event("startup")
def startup_event():
    global model, feature_names, label_encoder
    if not os.path.exists(MODEL_PATH):
        raise RuntimeError("Model file not found, please run train.py first")

    model = joblib.load(MODEL_PATH)
    feature_names = joblib.load(FEATURES_PATH)
    label_encoder = joblib.load(LABEL_ENCODER_PATH)


@app.get("/")
def root():
    return {"message": "AI NIDS service is running"}


@app.get("/health")
def health():
    return {
        "status": "UP",
        "modelLoaded": model is not None,
        "featureCount": len(feature_names) if feature_names else 0,
        "labels": list(label_encoder.classes_) if label_encoder else []
    }


def build_attack_level(attack_type: str) -> str:
    if attack_type == "BENIGN":
        return "LOW"
    if attack_type in ["DDoS", "DoS"]:
        return "CRITICAL"
    if attack_type in ["Bot", "Brute Force"]:
        return "HIGH"
    if attack_type in ["PortScan", "Web Attack", "Infiltration"]:
        return "MEDIUM"
    return "HIGH"


@app.post("/predict")
def predict(data: PredictInput):
    try:
        row = []
        for feature in feature_names:
            if feature not in data.features:
                raise HTTPException(status_code=422, detail=f"Missing field: {feature}")
            row.append(float(data.features[feature]))

        x = pd.DataFrame([row], columns=feature_names)
        pred_index = int(model.predict(x)[0])
        proba_array = model.predict_proba(x)[0]
        probability = float(np.max(proba_array))
        attack_type = str(label_encoder.inverse_transform([pred_index])[0])
        label = "BENIGN" if attack_type == "BENIGN" else "ATTACK"
        risk = build_attack_level(attack_type)

        return {
            "prediction": pred_index,
            "label": label,
            "attackType": attack_type,
            "probability": round(probability, 4),
            "riskLevel": risk,
            "message": "Detection completed"
        }
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.post("/batch_predict")
async def batch_predict(file: UploadFile = File(...)):
    try:
        df = pd.read_csv(file.file)
        df.columns = [c.strip() for c in df.columns]

        missing = [f for f in feature_names if f not in df.columns]
        if missing:
            raise HTTPException(status_code=422, detail=f"CSV missing fields: {missing}")

        x = df[feature_names].replace([float("inf"), float("-inf")], 0).fillna(0)
        pred_indices = model.predict(x)
        probas = model.predict_proba(x)

        results: List[Dict[str, Any]] = []
        for i, pred_index in enumerate(pred_indices):
            attack_type = str(label_encoder.inverse_transform([int(pred_index)])[0])
            label = "BENIGN" if attack_type == "BENIGN" else "ATTACK"
            risk = build_attack_level(attack_type)
            results.append({
                "rowIndex": i + 1,
                "label": label,
                "attackType": attack_type,
                "probability": round(float(np.max(probas[i])), 4),
                "riskLevel": risk,
                "srcIp": str(df.iloc[i]["src_ip"]) if "src_ip" in df.columns else "unknown"
            })

        total = len(results)
        attacks = len([r for r in results if r["label"] == "ATTACK"])
        benign = total - attacks

        return {
            "total": total,
            "attacks": attacks,
            "benign": benign,
            "records": results
        }
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
