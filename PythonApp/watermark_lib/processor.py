from PIL import Image
from .config import WatermarkConfig
from .position import WatermarkPosition


class WatermarkProcessor:

    @staticmethod
    def apply(
        base_path: str,
        watermark_path: str,
        output_path: str,
        config: WatermarkConfig
    ):
        base = Image.open(base_path).convert("RGBA")
        wm = Image.open(watermark_path).convert("RGBA")

        orig_w, orig_h = base.size

        # === MATCH JAVAFX: use actual image size (no distortion) ===
        img_w = orig_w
        img_h = orig_h

        # === SCALE WATERMARK ===
        wm_w = int(img_w * config.scale_ratio)
        scale = wm_w / wm.width
        wm_h = int(wm.height * scale)

        # clamp like Java
        if wm_w > img_w:
            wm_w = img_w
            wm_h = int(wm.height * (wm_w / wm.width))

        if wm_h > img_h:
            wm_h = img_h
            wm_w = int(wm.width * (wm_h / wm.height))

        wm = wm.resize((wm_w, wm_h), Image.LANCZOS)

        # === MARGINS ===
        margin_x = int(img_w * config.margin_x_ratio)
        margin_y = int(img_h * config.margin_y_ratio)

        pos = WatermarkPosition(config.position)

        x, y = 0, 0

        # === POSITION (EXACT SAME AS JAVA SWITCH) ===
        if pos == WatermarkPosition.TOP_LEFT:
            x, y = margin_x, margin_y

        elif pos == WatermarkPosition.TOP_CENTER:
            x = (img_w - wm_w) // 2
            y = margin_y

        elif pos == WatermarkPosition.TOP_RIGHT:
            x = img_w - wm_w - margin_x
            y = margin_y

        elif pos == WatermarkPosition.CENTER:
            x = (img_w - wm_w) // 2
            y = (img_h - wm_h) // 2

        elif pos == WatermarkPosition.BOTTOM_RIGHT:
            x = img_w - wm_w - margin_x
            y = img_h - wm_h - margin_y

        elif pos == WatermarkPosition.BOTTOM_LEFT:
            x = margin_x
            y = img_h - wm_h - margin_y

        elif pos == WatermarkPosition.BOTTOM_CENTER:
            x = (img_w - wm_w) // 2
            y = img_h - wm_h - margin_y

        elif pos == WatermarkPosition.CENTER_LEFT:
            x = margin_x
            y = (img_h - wm_h) // 2

        elif pos == WatermarkPosition.CENTER_RIGHT:
            x = img_w - wm_w - margin_x
            y = (img_h - wm_h) // 2

        # === CLAMP (same as Java) ===
        x = max(0, min(x, img_w - wm_w))
        y = max(0, min(y, img_h - wm_h))

        # === APPLY ===
        base.paste(wm, (x, y), wm)

        base.convert("RGB").save(output_path, "JPEG")