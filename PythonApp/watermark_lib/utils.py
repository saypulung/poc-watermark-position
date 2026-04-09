import json
from .config import WatermarkConfig

def load_config(path: str) -> WatermarkConfig:
    with open(path, "r") as f:
        data = json.load(f)

    return WatermarkConfig(
        position=data["position"],
        margin_x_ratio=data["margin_x_ratio"],
        margin_y_ratio=data["margin_y_ratio"],
        scale_ratio=data["scale_ratio"]
    )