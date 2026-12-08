package freemap.openglwrapper

import android.content.res.AssetManager
import android.graphics.BitmapFactory
import android.opengl.GLES20
import android.opengl.GLUtils
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import java.nio.IntBuffer

object OpenGLUtils {
    // http://stackoverflow.com/questions/6414003/using-surfacetexture-in-android
    // val GL_TEXTURE_EXTERNAL_OES = 0x8d65

    fun makeFloatBuffer(vertices: FloatArray): FloatBuffer {
        val bbuf = ByteBuffer.allocateDirect(vertices.size * Float.SIZE_BYTES)
        bbuf.order(ByteOrder.nativeOrder())
        val fbuf = bbuf.asFloatBuffer()
        fbuf.put(vertices)
        fbuf.position(0)
        return fbuf
    }

    fun makeShortBuffer(values: ShortArray): ShortBuffer {
        val bbuf = ByteBuffer.allocateDirect(values.size * Short.SIZE_BYTES)
        bbuf.order(ByteOrder.nativeOrder())
        val sbuf = bbuf.asShortBuffer()
        sbuf.put(values)
        sbuf.position(0)
        return sbuf
    }

    fun loadTextAsset(assets: AssetManager, filename: String): String {
        val file = assets.open(filename)
        val reader = BufferedReader(InputStreamReader(file))
        var code = ""
        var line = reader.readLine()
        while (line != null) {
            code += "${line}\n"
            line = reader.readLine()
        }
        return code
    }

    fun genTextures(n: Int = 1): IntArray {
        val textureIds = IntArray(n)
        GLES20.glGenTextures(n, textureIds, 0)
        return textureIds
    }

    fun genTexture() : Int{
        return genTextures(1)[0]
    }

    fun bindTextureToTextureUnit(
        textureId: Int,
        textureUnit: Int,
        textureType: Int = GLES20.GL_TEXTURE_2D
    ) {
        GLES20.glActiveTexture(textureUnit)
        GLES20.glBindTexture(textureType, textureId)
    }

    fun loadTextureFromFile(assetManager: AssetManager, texFile: String, textureUnit: Int): Int {
        val textureId = genTexture()
        if (textureId != 0) {
            bindTextureToTextureUnit(textureId, textureUnit)

            GLES20.glTexParameteri(
                GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_MIN_FILTER,
                GLES20.GL_NEAREST
            )
            GLES20.glTexParameteri(
                GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_MAG_FILTER,
                GLES20.GL_NEAREST
            )
            val options = BitmapFactory.Options().apply { inScaled = false }
            val inputStream = assetManager.open(texFile)
            val bmp = BitmapFactory.decodeStream(inputStream, null, options)
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
            bmp?.recycle()

        }
        return textureId
    }

    fun enableVertexAttribArray(shaderVarRef: Int) {
        GLES20.glEnableVertexAttribArray(shaderVarRef)
    }

    fun disableVertexAttribArray(shaderVarRef: Int) {
        GLES20.glDisableVertexAttribArray(shaderVarRef)
    }
    
    fun genGPUBuffers() : IntArray {
        val array = IntArray(2)
        GLES20.glGenBuffers(2, array, 0)
        return array
    }
    
    fun bufferVbo(vbuf: FloatBuffer, vBufId: Int) {
      GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vBufId)
      GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, vbuf.limit()*Float.SIZE_BYTES, vbuf, GLES20.GL_STATIC_DRAW)
    }
    
    fun bufferEbo(ibuf: ShortBuffer, iBufId: Int) {
      GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, iBufId)
      GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, ibuf.limit()*Short.SIZE_BYTES, ibuf, GLES20.GL_STATIC_DRAW)
    }
    
    fun bufferEbo(ibuf: IntBuffer, iBufId: Int) {
      GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, iBufId)
      GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, ibuf.limit()*Int.SIZE_BYTES, ibuf, GLES20.GL_STATIC_DRAW)
    }
}
