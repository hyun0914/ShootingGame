package roulette.example.mompc.shootinggame;

import android.opengl.GLSurfaceView;
import android.view.MotionEvent;

public class MainGLSurfaceView extends GLSurfaceView {

    private final MainGLRenderer mRenderer;
    private float mPreviousX;
    private float mPreviousY;

    public MainGLSurfaceView(MainActivity activity, int width, int height) {
        super(activity.getApplicationContext());
        setEGLContextClientVersion(2);
        mRenderer = new MainGLRenderer(activity, width, height);
        setRenderer(mRenderer);
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float x = e.getX();
        float y = e.getY();

        switch (e.getAction()) {
            case MotionEvent.ACTION_DOWN:
                mRenderer.shoot();
                mPreviousX = x;
                mPreviousY = y;
                break;
            case MotionEvent.ACTION_MOVE:
                mRenderer.coordinateXY(x - mPreviousX, y - mPreviousY, 0f);
                break;
        }

        mPreviousX = x;
        mPreviousY = y;
        return true;
    }
}