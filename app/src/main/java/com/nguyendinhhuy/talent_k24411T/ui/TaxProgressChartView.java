package com.nguyendinhhuy.talent_k24411T.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Custom Smart Taxer area chart showing layered coral bands, dashed guide grid (0 / 50 / 100),
 * a green milestone marker dot, vertical drop line, and floating coral callout pill.
 */
public class TaxProgressChartView extends View {

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bandTopPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bandMidPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bandLowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint topLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dropLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pillBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pillTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path pathTop = new Path();
    private final Path pathMid = new Path();
    private final Path pathLow = new Path();
    private final Path strokeCurve = new Path();
    private final RectF pillRect = new RectF();

    private float netRatio = 0.85f;
    private String calloutText = "6.1M ₫";
    private String[] xLabels = new String[]{"Gross", "Ins 10.5%", "Taxable", "Net"};

    public TaxProgressChartView(Context context) {
        super(context);
        init();
    }

    public TaxProgressChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public TaxProgressChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float dp = getResources().getDisplayMetrics().density;

        gridPaint.setColor(Color.parseColor("#2A2A30"));
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(1f * dp);
        gridPaint.setPathEffect(new DashPathEffect(new float[]{4f * dp, 5f * dp}, 0f));

        axisLabelPaint.setColor(Color.parseColor("#7D7E85"));
        axisLabelPaint.setTextSize(10.5f * dp);

        bandTopPaint.setColor(Color.parseColor("#F19B87"));
        bandTopPaint.setStyle(Paint.Style.FILL);

        bandMidPaint.setColor(Color.parseColor("#E8644B"));
        bandMidPaint.setStyle(Paint.Style.FILL);

        bandLowPaint.setColor(Color.parseColor("#F7C2B4"));
        bandLowPaint.setStyle(Paint.Style.FILL);

        topLinePaint.setColor(Color.WHITE);
        topLinePaint.setStyle(Paint.Style.STROKE);
        topLinePaint.setStrokeWidth(2.4f * dp);
        topLinePaint.setStrokeCap(Paint.Cap.ROUND);

        dropLinePaint.setColor(Color.parseColor("#A5B4FC"));
        dropLinePaint.setStyle(Paint.Style.STROKE);
        dropLinePaint.setStrokeWidth(1.4f * dp);
        dropLinePaint.setPathEffect(new DashPathEffect(new float[]{4f * dp, 4f * dp}, 0f));

        dotFillPaint.setColor(Color.parseColor("#22C55E"));
        dotFillPaint.setStyle(Paint.Style.FILL);

        dotStrokePaint.setColor(Color.WHITE);
        dotStrokePaint.setStyle(Paint.Style.STROKE);
        dotStrokePaint.setStrokeWidth(2.4f * dp);

        pillBgPaint.setColor(Color.parseColor("#E8644B"));
        pillBgPaint.setStyle(Paint.Style.FILL);

        pillTextPaint.setColor(Color.WHITE);
        pillTextPaint.setTextSize(11.5f * dp);
        pillTextPaint.setFakeBoldText(true);
        pillTextPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setChartData(float netTakeHomeRatio, @NonNull String calloutLabel) {
        this.netRatio = Math.max(0.15f, Math.min(1.0f, netTakeHomeRatio));
        this.calloutText = calloutLabel;
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        float dp = getResources().getDisplayMetrics().density;
        float leftPad = 32f * dp;
        float rightPad = 8f * dp;
        float topPad = 34f * dp;
        float bottomPad = 24f * dp;

        float chartLeft = leftPad;
        float chartRight = getWidth() - rightPad;
        float chartTop = topPad;
        float chartBottom = getHeight() - bottomPad;
        float chartW = Math.max(1f, chartRight - chartLeft);
        float chartH = Math.max(1f, chartBottom - chartTop);

        // Horizontal dashed gridlines & Y labels (100, 50, 0)
        String[] yLabels = {"100", "50", "0"};
        float[] yPos = {chartTop, chartTop + chartH * 0.5f, chartBottom};
        axisLabelPaint.setTextAlign(Paint.Align.LEFT);
        for (int i = 0; i < 3; i++) {
            canvas.drawLine(chartLeft, yPos[i], chartRight, yPos[i], gridPaint);
            canvas.drawText(yLabels[i], 0f, yPos[i] + 3.5f * dp, axisLabelPaint);
        }

        // Compute smooth rising curve points driven by netRatio
        float endY = chartBottom - chartH * Math.max(0.35f, netRatio);
        float ctrlX = chartLeft + chartW * 0.52f;
        float ctrlY = chartBottom - chartH * (netRatio * 0.28f);

        // Band 1 (Top coral light layer)
        pathTop.reset();
        pathTop.moveTo(chartLeft, chartBottom);
        pathTop.quadTo(ctrlX, ctrlY, chartRight, endY);
        pathTop.lineTo(chartRight, chartBottom);
        pathTop.close();
        canvas.drawPath(pathTop, bandTopPaint);

        // Band 2 (Middle vibrant coral layer)
        float midEndY = chartBottom - (chartBottom - endY) * 0.56f;
        float midCtrlY = chartBottom - (chartBottom - ctrlY) * 0.52f;
        pathMid.reset();
        pathMid.moveTo(chartLeft, chartBottom);
        pathMid.quadTo(ctrlX, midCtrlY, chartRight, midEndY);
        pathMid.lineTo(chartRight, chartBottom);
        pathMid.close();
        canvas.drawPath(pathMid, bandMidPaint);

        // Band 3 (Bottom blush layer)
        float lowEndY = chartBottom - (chartBottom - endY) * 0.24f;
        float lowCtrlY = chartBottom - (chartBottom - ctrlY) * 0.22f;
        pathLow.reset();
        pathLow.moveTo(chartLeft, chartBottom);
        pathLow.quadTo(ctrlX, lowCtrlY, chartRight, lowEndY);
        pathLow.lineTo(chartRight, chartBottom);
        pathLow.close();
        canvas.drawPath(pathLow, bandLowPaint);

        // Highlighted milestone point at t = 0.64 along the quadratic bezier
        float t = 0.64f;
        float oneMinusT = 1f - t;
        float dotX = oneMinusT * oneMinusT * chartLeft + 2 * oneMinusT * t * ctrlX + t * t * chartRight;
        float dotY = oneMinusT * oneMinusT * chartBottom + 2 * oneMinusT * t * ctrlY + t * t * endY;

        // Crisp white leading edge from start up to marker
        strokeCurve.reset();
        strokeCurve.moveTo(chartLeft, chartBottom);
        float subCtrlX = oneMinusT * chartLeft + t * ctrlX;
        float subCtrlY = oneMinusT * chartBottom + t * ctrlY;
        strokeCurve.quadTo(subCtrlX, subCtrlY, dotX, dotY);
        canvas.drawPath(strokeCurve, topLinePaint);

        // Vertical dashed indicator line under dot
        canvas.drawLine(dotX, dotY, dotX, chartBottom, dropLinePaint);

        // Green marker dot with white ring
        float dotRadius = 5.5f * dp;
        canvas.drawCircle(dotX, dotY, dotRadius, dotFillPaint);
        canvas.drawCircle(dotX, dotY, dotRadius, dotStrokePaint);

        // Floating coral callout pill above dot
        float textW = pillTextPaint.measureText(calloutText);
        float pillW = Math.max(66f * dp, textW + 22f * dp);
        float pillH = 26f * dp;
        float pillLeft = Math.max(chartLeft, Math.min(chartRight - pillW, dotX - pillW * 0.5f));
        float pillBottom = Math.max(pillH + 2f * dp, dotY - 12f * dp);
        float pillTop = pillBottom - pillH;

        pillRect.set(pillLeft, pillTop, pillLeft + pillW, pillBottom);
        canvas.drawRoundRect(pillRect, 8f * dp, 8f * dp, pillBgPaint);

        Paint.FontMetrics fm = pillTextPaint.getFontMetrics();
        float textY = pillRect.centerY() - (fm.ascent + fm.descent) * 0.5f;
        canvas.drawText(calloutText, pillRect.centerX(), textY, pillTextPaint);

        // Bottom X labels
        axisLabelPaint.setTextAlign(Paint.Align.CENTER);
        float step = chartW / xLabels.length;
        for (int i = 0; i < xLabels.length; i++) {
            float lx = chartLeft + step * (i + 0.5f);
            axisLabelPaint.setColor(i == 2 ? Color.WHITE : Color.parseColor("#7D7E85"));
            canvas.drawText(xLabels[i], lx, getHeight() - 4f * dp, axisLabelPaint);
        }
    }
}
