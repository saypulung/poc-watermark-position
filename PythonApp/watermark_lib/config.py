from dataclasses import dataclass

@dataclass
class WatermarkConfig:
    position: str
    margin_x_ratio: float
    margin_y_ratio: float
    scale_ratio: float