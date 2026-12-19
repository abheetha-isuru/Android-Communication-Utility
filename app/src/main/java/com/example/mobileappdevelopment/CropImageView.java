package com.example.mobileappdevelopment;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class CropImageView extends View {

    private Bitmap bitmap;
    private Rect cropRect;
    private boolean isDragging = false;
    private int dragMode = -1; // 0=TL, 1=TR, 2=BL, 3=BR, 4=MOVE

    // Store initial touch position and crop rect state
    private float startTouchX, startTouchY;
    private int startLeft, startTop, startRight, startBottom;

    private Paint borderPaint = new Paint();
    private Paint overlayPaint = new Paint();
    private Paint handlePaint = new Paint();

    private float scale = 1f;
    private float offsetX = 0f;
    private float offsetY = 0f;

    public CropImageView(Context context) {
        super(context);
        init();
    }

    public CropImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CropImageView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        borderPaint.setColor(Color.WHITE);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(4);

        overlayPaint.setColor(Color.BLACK);
        overlayPaint.setAlpha(150);

        handlePaint.setColor(Color.parseColor("#3B82F6"));
        handlePaint.setStyle(Paint.Style.FILL);

        cropRect = new Rect(0, 0, 100, 100);
    }

    public void setBitmap(Bitmap bitmap) {
        this.bitmap = bitmap;
        if (bitmap != null) {
            int w = bitmap.getWidth();
            int h = bitmap.getHeight();
            int marginW = w / 8;
            int marginH = h / 8;
            cropRect = new Rect(marginW, marginH, w - marginW, h - marginH);
        }
        invalidate();
    }

    public Rect getCropRect() {
        if (cropRect == null) return null;
        return new Rect(cropRect);
    }

    public void resetCrop() {
        if (bitmap != null) {
            int w = bitmap.getWidth();
            int h = bitmap.getHeight();
            int marginW = w / 8;
            int marginH = h / 8;
            cropRect = new Rect(marginW, marginH, w - marginW, h - marginH);
            invalidate();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (bitmap == null || cropRect == null) {
            canvas.drawColor(Color.parseColor("#1A1A1A"));
            return;
        }

        int viewWidth = getWidth();
        int viewHeight = getHeight();

        float scaleX = (float) viewWidth / bitmap.getWidth();
        float scaleY = (float) viewHeight / bitmap.getHeight();
        scale = Math.min(scaleX, scaleY);

        float imgWidth = bitmap.getWidth() * scale;
        float imgHeight = bitmap.getHeight() * scale;
        offsetX = (viewWidth - imgWidth) / 2;
        offsetY = (viewHeight - imgHeight) / 2;

        canvas.drawColor(Color.parseColor("#1A1A1A"));

        Matrix matrix = new Matrix();
        matrix.postScale(scale, scale);
        matrix.postTranslate(offsetX, offsetY);
        canvas.drawBitmap(bitmap, matrix, null);

        float cropLeft = offsetX + cropRect.left * scale;
        float cropTop = offsetY + cropRect.top * scale;
        float cropRight = offsetX + cropRect.right * scale;
        float cropBottom = offsetY + cropRect.bottom * scale;

        // Draw overlay outside crop
        canvas.drawRect(0, 0, viewWidth, cropTop, overlayPaint);
        canvas.drawRect(0, cropBottom, viewWidth, viewHeight, overlayPaint);
        canvas.drawRect(0, cropTop, cropLeft, cropBottom, overlayPaint);
        canvas.drawRect(cropRight, cropTop, viewWidth, cropBottom, overlayPaint);

        // Draw crop border
        canvas.drawRect(cropLeft, cropTop, cropRight, cropBottom, borderPaint);

        // Draw corner handles
        int handleSize = 40;
        float halfHandle = handleSize / 2;

        // TL corner
        canvas.drawCircle(cropLeft, cropTop, halfHandle, handlePaint);
        // TR corner
        canvas.drawCircle(cropRight, cropTop, halfHandle, handlePaint);
        // BL corner
        canvas.drawCircle(cropLeft, cropBottom, halfHandle, handlePaint);
        // BR corner
        canvas.drawCircle(cropRight, cropBottom, halfHandle, handlePaint);

        // Draw small lines on edges to indicate drag areas
        Paint edgePaint = new Paint();
        edgePaint.setColor(Color.WHITE);
        edgePaint.setStrokeWidth(2);
        edgePaint.setAlpha(100);

        // Top edge
        canvas.drawLine(cropLeft + 20, cropTop, cropRight - 20, cropTop, edgePaint);
        // Bottom edge
        canvas.drawLine(cropLeft + 20, cropBottom, cropRight - 20, cropBottom, edgePaint);
        // Left edge
        canvas.drawLine(cropLeft, cropTop + 20, cropLeft, cropBottom - 20, edgePaint);
        // Right edge
        canvas.drawLine(cropRight, cropTop + 20, cropRight, cropBottom - 20, edgePaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (bitmap == null || cropRect == null) return false;

        float x = event.getX();
        float y = event.getY();

        // Convert screen coordinates to bitmap coordinates
        float bitmapX = (x - offsetX) / scale;
        float bitmapY = (y - offsetY) / scale;

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                // Calculate crop rectangle in screen coordinates
                float cropLeft = offsetX + cropRect.left * scale;
                float cropTop = offsetY + cropRect.top * scale;
                float cropRight = offsetX + cropRect.right * scale;
                float cropBottom = offsetY + cropRect.bottom * scale;

                float handleSize = 60;

                // Check which handle was touched (in screen coordinates)
                if (isNear(x, y, cropLeft, cropTop, handleSize)) {
                    dragMode = 0; // Top-Left
                    isDragging = true;
                    startTouchX = bitmapX;
                    startTouchY = bitmapY;
                    startLeft = cropRect.left;
                    startTop = cropRect.top;
                    startRight = cropRect.right;
                    startBottom = cropRect.bottom;
                    return true;
                } else if (isNear(x, y, cropRight, cropTop, handleSize)) {
                    dragMode = 1; // Top-Right
                    isDragging = true;
                    startTouchX = bitmapX;
                    startTouchY = bitmapY;
                    startLeft = cropRect.left;
                    startTop = cropRect.top;
                    startRight = cropRect.right;
                    startBottom = cropRect.bottom;
                    return true;
                } else if (isNear(x, y, cropLeft, cropBottom, handleSize)) {
                    dragMode = 2; // Bottom-Left
                    isDragging = true;
                    startTouchX = bitmapX;
                    startTouchY = bitmapY;
                    startLeft = cropRect.left;
                    startTop = cropRect.top;
                    startRight = cropRect.right;
                    startBottom = cropRect.bottom;
                    return true;
                } else if (isNear(x, y, cropRight, cropBottom, handleSize)) {
                    dragMode = 3; // Bottom-Right
                    isDragging = true;
                    startTouchX = bitmapX;
                    startTouchY = bitmapY;
                    startLeft = cropRect.left;
                    startTop = cropRect.top;
                    startRight = cropRect.right;
                    startBottom = cropRect.bottom;
                    return true;
                } else if (x >= cropLeft && x <= cropRight && y >= cropTop && y <= cropBottom) {
                    dragMode = 4; // Move entire rectangle
                    isDragging = true;
                    startTouchX = bitmapX;
                    startTouchY = bitmapY;
                    startLeft = cropRect.left;
                    startTop = cropRect.top;
                    startRight = cropRect.right;
                    startBottom = cropRect.bottom;
                    return true;
                }
                break;

            case MotionEvent.ACTION_MOVE:
                if (isDragging) {
                    float dx = bitmapX - startTouchX;
                    float dy = bitmapY - startTouchY;

                    int newLeft = startLeft;
                    int newTop = startTop;
                    int newRight = startRight;
                    int newBottom = startBottom;

                    switch (dragMode) {
                        case 0: // Top-Left corner
                            newLeft = startLeft + (int) dx;
                            newTop = startTop + (int) dy;
                            // Ensure minimum size and don't flip
                            if (newRight - newLeft < 30) newLeft = newRight - 30;
                            if (newBottom - newTop < 30) newTop = newBottom - 30;
                            // Keep within image bounds
                            newLeft = Math.max(0, newLeft);
                            newTop = Math.max(0, newTop);
                            break;

                        case 1: // Top-Right corner
                            newRight = startRight + (int) dx;
                            newTop = startTop + (int) dy;
                            if (newRight - newLeft < 30) newRight = newLeft + 30;
                            if (newBottom - newTop < 30) newTop = newBottom - 30;
                            newRight = Math.min(bitmap.getWidth(), newRight);
                            newTop = Math.max(0, newTop);
                            break;

                        case 2: // Bottom-Left corner
                            newLeft = startLeft + (int) dx;
                            newBottom = startBottom + (int) dy;
                            if (newRight - newLeft < 30) newLeft = newRight - 30;
                            if (newBottom - newTop < 30) newBottom = newTop + 30;
                            newLeft = Math.max(0, newLeft);
                            newBottom = Math.min(bitmap.getHeight(), newBottom);
                            break;

                        case 3: // Bottom-Right corner
                            newRight = startRight + (int) dx;
                            newBottom = startBottom + (int) dy;
                            if (newRight - newLeft < 30) newRight = newLeft + 30;
                            if (newBottom - newTop < 30) newBottom = newTop + 30;
                            newRight = Math.min(bitmap.getWidth(), newRight);
                            newBottom = Math.min(bitmap.getHeight(), newBottom);
                            break;

                        case 4: // Move entire rectangle
                            int width = startRight - startLeft;
                            int height = startBottom - startTop;
                            newLeft = startLeft + (int) dx;
                            newTop = startTop + (int) dy;
                            newRight = newLeft + width;
                            newBottom = newTop + height;
                            // Keep within image bounds
                            if (newLeft < 0) { newLeft = 0; newRight = width; }
                            if (newTop < 0) { newTop = 0; newBottom = height; }
                            if (newRight > bitmap.getWidth()) { newRight = bitmap.getWidth(); newLeft = newRight - width; }
                            if (newBottom > bitmap.getHeight()) { newBottom = bitmap.getHeight(); newTop = newBottom - height; }
                            break;
                    }

                    // Final validation
                    if (newLeft < 0) newLeft = 0;
                    if (newTop < 0) newTop = 0;
                    if (newRight > bitmap.getWidth()) newRight = bitmap.getWidth();
                    if (newBottom > bitmap.getHeight()) newBottom = bitmap.getHeight();
                    if (newRight - newLeft < 30) newRight = newLeft + 30;
                    if (newBottom - newTop < 30) newBottom = newTop + 30;

                    cropRect.set(newLeft, newTop, newRight, newBottom);
                    invalidate();
                }
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                isDragging = false;
                dragMode = -1;
                break;
        }

        return true;
    }

    private boolean isNear(float x, float y, float cx, float cy, float radius) {
        return Math.abs(x - cx) < radius && Math.abs(y - cy) < radius;
    }
}