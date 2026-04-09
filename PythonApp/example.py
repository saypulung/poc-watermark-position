from watermark_lib.processor import WatermarkProcessor
from watermark_lib.utils import load_config

config = load_config("../watermark.json")

WatermarkProcessor.apply(
    base_path="/Users/pulung/Documents/photo_tagging/test11.jpg",
    watermark_path="/Users/pulung/Documents/photo_tagging/watermark-semarang10.png",
    output_path="output.jpg",
    config=config
)