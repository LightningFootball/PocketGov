package com.pocketgov.util;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

/**
 * 可拖动的浮动操作按钮
 * 支持拖拽和自动吸附停靠功能
 */
public class DraggableFloatingActionButton extends FloatingActionButton {
    private static final int MARGIN = 16; // 边缘安全距离，单位dp
    
    private float lastTouchX;
    private float lastTouchY;
    private float originalX;
    private float originalY;
    private boolean isDragging = false;
    private int screenWidth;
    private int screenHeight;
    private int buttonWidth;
    private int buttonHeight;
    private final int margin;
    
    // 跟随的TextView
    private TextView followingTextView;
    
    public DraggableFloatingActionButton(Context context) {
        this(context, null);
    }
    
    public DraggableFloatingActionButton(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }
    
    public DraggableFloatingActionButton(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        // 将dp转换为px
        margin = (int) (MARGIN * context.getResources().getDisplayMetrics().density);
        
        // 在按钮布局完成后计算屏幕尺寸
        setOnLayoutChangeListener();
    }
    
    private void setOnLayoutChangeListener() {
        addOnLayoutChangeListener(new OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom, 
                                     int oldLeft, int oldTop, int oldRight, int oldBottom) {
                removeOnLayoutChangeListener(this);
                buttonWidth = right - left;
                buttonHeight = bottom - top;
                
                // 获取父视图尺寸（屏幕尺寸）
                ViewGroup parent = (ViewGroup) getParent();
                if (parent != null) {
                    screenWidth = parent.getWidth();
                    screenHeight = parent.getHeight();
                }
            }
        });
    }
    
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) {
            return false;
        }
        
        ViewGroup.MarginLayoutParams layoutParams = (ViewGroup.MarginLayoutParams) getLayoutParams();
        
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                // 记录初始触摸位置
                lastTouchX = event.getRawX();
                lastTouchY = event.getRawY();
                // 记录按钮初始位置
                originalX = getX();
                originalY = getY();
                isDragging = false;
                break;
                
            case MotionEvent.ACTION_MOVE:
                // 计算触摸点移动的距离
                float dx = event.getRawX() - lastTouchX;
                float dy = event.getRawY() - lastTouchY;
                
                // 如果移动距离足够大，认为是拖动操作
                if (!isDragging && (Math.abs(dx) > 5 || Math.abs(dy) > 5)) {
                    isDragging = true;
                }
                
                if (isDragging) {
                    // 更新按钮位置
                    float newX = originalX + dx;
                    float newY = originalY + dy;
                    
                    // 确保按钮不会超出屏幕边界
                    newX = Math.max(margin, Math.min(newX, screenWidth - buttonWidth - margin));
                    newY = Math.max(margin, Math.min(newY, screenHeight - buttonHeight - margin));
                    
                    setX(newX);
                    setY(newY);
                    return true;
                }
                break;
                
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (isDragging) {
                    // 拖动结束，执行自动吸附
                    snapToEdge();
                    isDragging = false;
                    return true;
                }
                break;
        }
        
        // 如果不是拖动操作，交给父类处理（点击事件）
        return isDragging || super.onTouchEvent(event);
    }
    
    /**
     * 自动吸附到最近的边缘
     */
    private void snapToEdge() {
        float currentX = getX();
        float currentY = getY();
        
        // 计算到左右两边的距离
        float distanceToLeft = currentX - margin;
        float distanceToRight = (screenWidth - buttonWidth - margin) - currentX;
        
        // 只比较左右两边的距离
        float targetX;
        if (distanceToLeft <= distanceToRight) {
            // 吸附到左边
            targetX = margin;
        } else {
            // 吸附到右边
            targetX = screenWidth - buttonWidth - margin;
        }
        
        // 保持Y轴位置不变，只在X轴方向吸附
        animate()
            .x(targetX)
            .setDuration(200)
            .start();
    }
    
    /**
     * 设置跟随的TextView
     * @param textView 需要跟随移动的TextView
     */
    public void setFollowingTextView(TextView textView) {
        this.followingTextView = textView;
    }
    
    /**
     * 更新跟随TextView的位置
     */
    private void updateFollowingTextPosition() {
        if (followingTextView != null) {
            // 居中定位
            followingTextView.setX(getX() + (getWidth() - followingTextView.getWidth()) / 2);
            followingTextView.setY(getY() + (getHeight() - followingTextView.getHeight()) / 2);
        }
    }
    
    @Override
    public void setX(float x) {
        super.setX(x);
        updateFollowingTextPosition();
    }
    
    @Override
    public void setY(float y) {
        super.setY(y);
        updateFollowingTextPosition();
    }
} 