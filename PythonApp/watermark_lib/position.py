from enum import Enum

class WatermarkPosition(str, Enum):
    TOP_LEFT = "top-left"
    TOP_CENTER = "top-center"
    TOP_RIGHT = "top-right"

    CENTER_LEFT = "left-center"
    CENTER = "center"
    CENTER_RIGHT = "right-center"

    BOTTOM_LEFT = "bottom-left"
    BOTTOM_CENTER = "bottom-center"
    BOTTOM_RIGHT = "bottom-right"