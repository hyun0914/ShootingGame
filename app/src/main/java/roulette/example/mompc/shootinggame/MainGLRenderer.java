package roulette.example.mompc.shootinggame;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView.Renderer;
import android.opengl.GLUtils;
import android.opengl.Matrix;

import java.util.concurrent.CopyOnWriteArrayList;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class MainGLRenderer implements Renderer {

    // 행렬
    private final float[] mMtrxProjection = new float[16];
    private final float[] mMtrxView = new float[16];
    private final float[] mMtrxProjectionAndView = new float[16];

    // 프로그램
    private static int mProgramImage;
    long mLastTime;

    // 디바이스 크기
    public static int mDeviceWidth = 0;
    public static int mDeviceHeight = 0;

    // 컨텍스트
    MainActivity mActivity;
    Context mContext;

    // 텍스처 핸들
    int hPlain = 0;
    int hBackground = 1;
    int hBullet = 2;

    // 뷰 오브젝트
    Sprite vPlain;
    Sprite vBackground;
    Sprite vBullet;

    // 총알 리스트
    CopyOnWriteArrayList<float[]> bullets = new CopyOnWriteArrayList<>();

    // 플레이어 이동값
    float ddx, ddy, ddz;

    // 카메라 Z 거리
    public static float cameraZ = 1000;

    // 쉐이더
    public static final String vs_Image =
            "uniform mat4 uMVPMatrix;" +
                    "attribute vec4 vPosition;" +
                    "attribute vec2 a_texCoord;" +
                    "varying vec2 v_texCoord;" +
                    "void main() {" +
                    "  gl_Position = uMVPMatrix * vPosition;" +
                    "  v_texCoord = a_texCoord;" +
                    "}";

    public static final String fs_Image =
            "precision mediump float;" +
                    "varying vec2 v_texCoord;" +
                    "uniform sampler2D s_texture;" +
                    "void main() {" +
                    "  gl_FragColor = texture2D(s_texture, v_texCoord);" +
                    "}";

    // 생성자
    public MainGLRenderer(MainActivity activity, int width, int height) {
        mActivity = activity;
        mContext = activity.getApplicationContext();
        mLastTime = System.currentTimeMillis() + 100;
        mDeviceWidth = width;
        mDeviceHeight = height;
    }

    public void onPause() {}

    public void onResume() {
        mLastTime = System.currentTimeMillis();
    }

    // 투영 행렬 계산
    public void calMatrix(int width, int height) {
        float halfWidth = width / 2;
        float halfHeight = height / 2;
        float cameraZ = this.cameraZ < 0 ? this.cameraZ * -1 : this.cameraZ;

        Matrix.setIdentityM(mMtrxProjection, 0);
        Matrix.setIdentityM(mMtrxView, 0);
        Matrix.setIdentityM(mMtrxProjectionAndView, 0);

        Matrix.frustumM(mMtrxProjection, 0,
                -halfWidth / cameraZ, halfWidth / cameraZ,
                halfHeight / cameraZ, -halfHeight / cameraZ,
                1, cameraZ * 2);

        Matrix.setLookAtM(mMtrxView, 0,
                halfWidth, halfHeight, cameraZ,
                halfWidth, halfHeight, 0f,
                0.0f, 1.0f, 0.0f);

        Matrix.multiplyMM(mMtrxProjectionAndView, 0, mMtrxProjection, 0, mMtrxView, 0);
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        calMatrix(width, height);
        GLES20.glViewport(0, 0, mDeviceWidth, mDeviceHeight);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        loadResources();
    }

    // 리소스 로드
    private void loadResources() {
        int vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, vs_Image);
        int fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, fs_Image);
        mProgramImage = GLES20.glCreateProgram();
        GLES20.glAttachShader(mProgramImage, vertexShader);
        GLES20.glAttachShader(mProgramImage, fragmentShader);
        GLES20.glLinkProgram(mProgramImage);
        GLES20.glUseProgram(mProgramImage);

        Bitmap image;

        image = BitmapFactory.decodeResource(mContext.getResources(),
                mContext.getResources().getIdentifier("drawable/player", null, mContext.getPackageName()));
        int imageHandle = bindTexture(image, hPlain);
        vPlain = new Sprite(mProgramImage, 650, 2300);
        vPlain.setBitmap(imageHandle, 120, 200);

        image = BitmapFactory.decodeResource(mContext.getResources(),
                mContext.getResources().getIdentifier("drawable/background", null, mContext.getPackageName()));
        imageHandle = bindTexture(image, hBackground);
        vBackground = new Sprite(mProgramImage, 0, 0);
        vBackground.setBitmap(imageHandle, mDeviceWidth, mDeviceHeight);

        image = BitmapFactory.decodeResource(mContext.getResources(),
                mContext.getResources().getIdentifier("drawable/bullet", null, mContext.getPackageName()));
        imageHandle = bindTexture(image, hBullet);
        vBullet = new Sprite(mProgramImage, 0, 0);
        vBullet.setBitmap(imageHandle, 15, 50);
    }

    public static int loadShader(int type, String shaderCode) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, shaderCode);
        GLES20.glCompileShader(shader);
        return shader;
    }

    public int bindTexture(Bitmap bitmap, int handle) {
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, handle);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0);
        bitmap.recycle();
        return handle;
    }

    @Override
    public void onDrawFrame(GL10 unused) {
        long now = System.currentTimeMillis();
        if (mLastTime > now) return;

        try {
            Thread.sleep(1000 / 30);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        mLastTime = now;
        update();
        draw();
    }

    public void update() {
        moveBullets();
    }

    public void draw() {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        vBackground.draw(mMtrxProjectionAndView);
        vPlain.draw(mMtrxProjectionAndView);
        for (float[] bullet : bullets) {
            vBullet.x = bullet[0];
            vBullet.y = bullet[1];
            vBullet.draw(mMtrxProjectionAndView);
        }
    }

    // 총알 이동 및 범위 밖 제거
    public void moveBullets() {
        for (int i = bullets.size() - 1; i >= 0; i--) {
            bullets.get(i)[1] -= 20;
            if (bullets.get(i)[1] < 0) {
                bullets.remove(i);
            }
        }
    }

    // 플레이어 이동
    public void coordinateXY(float dx, float dy, float dz) {
        this.ddx = dx;
        this.ddy = dy;
        this.ddz = dz;
        vPlain.move(ddx, ddy, ddz);
    }

    // 총알 발사
    public void shoot() {
        bullets.add(new float[]{vPlain.x, vPlain.y});
    }
}