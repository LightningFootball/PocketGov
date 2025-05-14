package com.pocketgov.util;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

/**
 * Draggable Floating Action Button
 * Supports drag functionality and automatic edge snapping.
 * 
 * @author Zerun Li @u8014096
 */
public class DraggableFloatingActionButton extends FloatingActionButton {
    private static final int MARGIN = 16; // Safety margin from screen edges, in dp
    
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
    
    // TextView that follows the button
    private TextView followingTextView;
    
    public DraggableFloatingActionButton(Context context) {
        this(context, null);
    }
    
    public DraggableFloatingActionButton(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }
    
    public DraggableFloatingActionButton(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        // Convert dp to px
        margin = (int) (MARGIN * context.getResources().getDisplayMetrics().density);
        
        // Calculate screen dimensions after layout is complete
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
                
                // Get parent view dimensions (screen dimensions)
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
                // Record initial touch position
                lastTouchX = event.getRawX();
                lastTouchY = event.getRawY();
                // Record initial button position
                originalX = getX();
                originalY = getY();
                isDragging = false;
                break;
                
            case MotionEvent.ACTION_MOVE:
                // Calculate touch point movement distance
                float dx = event.getRawX() - lastTouchX;
                float dy = event.getRawY() - lastTouchY;
                
                // If movement distance is large enough, consider it a drag operation
                if (!isDragging && (Math.abs(dx) > 5 || Math.abs(dy) > 5)) {
                    isDragging = true;
                }
                
                if (isDragging) {
                    // Update button position
                    float newX = originalX + dx;
                    float newY = originalY + dy;
                    
                    // Ensure the button doesn't move beyond screen boundaries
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
                    // Dragging ends, perform automatic snapping
                    snapToEdge();
                    isDragging = false;
                    return true;
                }
                break;
        }
        
        // If not a drag operation, let the parent class handle it (click event)
        return isDragging || super.onTouchEvent(event);
    }
    
    /**
     * Automatically snap to the nearest horizontal edge (left or right)
     */
    private void snapToEdge() {
        float currentX = getX();
        float currentY = getY();
        
        // Calculate distance to left and right edges
        float distanceToLeft = currentX - margin;
        float distanceToRight = (screenWidth - buttonWidth - margin) - currentX;
        
        // Compare only left and right edge distances
        float targetX;
        if (distanceToLeft <= distanceToRight) {
            // Snap to left edge
            targetX = margin;
        } else {
            // Snap to right edge
            targetX = screenWidth - buttonWidth - margin;
        }
        
        // Keep Y-axis position unchanged, only snap in X-axis direction
        animate()
            .x(targetX)
            .setDuration(200)
            .setUpdateListener(animation -> updateFollowingTextPosition())
            .start();
    }
    
    /**
     * Set a TextView to follow this button's movement
     * @param textView TextView that should follow this button
     */
    public void setFollowingTextView(TextView textView) {
        this.followingTextView = textView;
    }
    
    /**
     * Update the position of the following TextView to stay centered on this button
     */
    private void updateFollowingTextPosition() {
        if (followingTextView != null) {
            // Center the text view on the button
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