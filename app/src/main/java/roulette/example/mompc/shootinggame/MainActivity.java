package roulette.example.mompc.shootinggame;

import android.os.Bundle;
import android.view.WindowInsets;
import android.view.WindowMetrics;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private MainGLSurfaceView mGLSurfaceView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        if (getWindow().getInsetsController() != null) {
            getWindow().getInsetsController().hide(WindowInsets.Type.statusBars());
        }

        WindowMetrics windowMetrics = getWindowManager().getCurrentWindowMetrics();
        int width = windowMetrics.getBounds().width();
        int height = windowMetrics.getBounds().height();


        mGLSurfaceView = new MainGLSurfaceView(this, width, height);
        setContentView(mGLSurfaceView);
    }
}