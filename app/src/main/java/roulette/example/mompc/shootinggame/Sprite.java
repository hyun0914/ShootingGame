package roulette.example.mompc.shootinggame;

import android.opengl.GLES20;
import android.opengl.Matrix;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

public class Sprite {

    // 쉐이더 핸들
    private static int mProgramImage;
    private int mPositionHandle;
    private int mTexCoordLoc;
    private int mtrxhandle;
    private int mSamplerLoc;

    // 버퍼
    private FloatBuffer mVertexBuffer;
    private ShortBuffer mDrawListBuffer;
    private FloatBuffer mUvBuffer;

    // 인덱스, UV (공유 가능한 데이터)
    private static short[] mIndices;
    private static float[] mUvs;

    // 버텍스
    private float[] mVertices;

    // 텍스처 핸들
    private int mHandleBitmap;

    // 크기
    private int mWidth;
    private float mHeight;

    // 행렬
    private float[] mTranslationMatrix = new float[16];
    private float[] mMVPMatrix = new float[16];

    // 위치
    float x, y, z;

    // 생성자
    public Sprite(int programImage, float x, float y) {
        this.x = x;
        this.y = y;
        mProgramImage = programImage;
        mPositionHandle = GLES20.glGetAttribLocation(mProgramImage, "vPosition");
        mTexCoordLoc = GLES20.glGetAttribLocation(mProgramImage, "a_texCoord");
        mtrxhandle = GLES20.glGetUniformLocation(mProgramImage, "uMVPMatrix");
        mSamplerLoc = GLES20.glGetUniformLocation(mProgramImage, "s_texture");
    }

    // 텍스처 및 크기 설정
    public void setBitmap(int handle, int width, int height) {
        this.mWidth = width;
        this.mHeight = height;
        mHandleBitmap = handle;
        setupBuffer();
    }

    // 버퍼 초기화
    private void setupBuffer() {
        mVertices = new float[]{
                0,      0,       0.0f,
                0,      mHeight, 0.0f,
                mWidth, mHeight, 0.0f,
                mWidth, 0,       0.0f,
        };

        mIndices = new short[]{0, 1, 2, 0, 2, 3};

        ByteBuffer bb = ByteBuffer.allocateDirect(mVertices.length * 4);
        bb.order(ByteOrder.nativeOrder());
        mVertexBuffer = bb.asFloatBuffer();
        mVertexBuffer.put(mVertices);
        mVertexBuffer.position(0);

        ByteBuffer dlb = ByteBuffer.allocateDirect(mIndices.length * 2);
        dlb.order(ByteOrder.nativeOrder());
        mDrawListBuffer = dlb.asShortBuffer();
        mDrawListBuffer.put(mIndices);
        mDrawListBuffer.position(0);

        mUvs = new float[]{
                0.0f, 0.0f,
                0.0f, 1.0f,
                1.0f, 1.0f,
                1.0f, 0.0f
        };

        ByteBuffer bbUvs = ByteBuffer.allocateDirect(mUvs.length * 4);
        bbUvs.order(ByteOrder.nativeOrder());
        mUvBuffer = bbUvs.asFloatBuffer();
        mUvBuffer.put(mUvs);
        mUvBuffer.position(0);
    }

    // 위치 이동 (누적)
    public void move(float dx, float dy, float dz) {
        this.x += dx;
        this.y += dy;
        this.z = dz;
    }

    // 그리기
    void draw(float[] m) {
        Matrix.setIdentityM(mTranslationMatrix, 0);
        Matrix.translateM(mTranslationMatrix, 0, x, y, 0f);
        Matrix.multiplyMM(mMVPMatrix, 0, m, 0, mTranslationMatrix, 0);

        GLES20.glEnableVertexAttribArray(mPositionHandle);
        GLES20.glVertexAttribPointer(mPositionHandle, 3, GLES20.GL_FLOAT, false, 0, mVertexBuffer);
        GLES20.glEnableVertexAttribArray(mTexCoordLoc);
        GLES20.glVertexAttribPointer(mTexCoordLoc, 2, GLES20.GL_FLOAT, false, 0, mUvBuffer);

        GLES20.glUniformMatrix4fv(mtrxhandle, 1, false, mMVPMatrix, 0);

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mHandleBitmap);
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, mIndices.length, GLES20.GL_UNSIGNED_SHORT, mDrawListBuffer);
        GLES20.glDisableVertexAttribArray(mPositionHandle);
        GLES20.glDisableVertexAttribArray(mTexCoordLoc);
    }
}