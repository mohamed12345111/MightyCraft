package Rendering.Objects;

import org.lwjgl.system.MemoryStack;

import java.io.IOException;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;

import static org.lwjgl.opengl.GL33.*;

public final class Face {

    private int vao;
    private int vbo;
    private int program;

    public void init() {
        float[] verts = {
                0f, 0f, 1f,
                1f, 0f, 1f,
                1f, 1f, 1f,
                0f, 0f, 1f,
                1f, 1f, 1f,
                0f, 1f, 1f
        };
        vao = glGenVertexArrays();
        vbo = glGenBuffers();

        glBindVertexArray(vao);
        glBindBuffer(GL_ARRAY_BUFFER, vbo);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer buf = stack.mallocFloat(verts.length);
            buf.put(verts).flip();
            glBufferData(GL_ARRAY_BUFFER, buf, GL_STATIC_DRAW);
        }

        glVertexAttribPointer(0, 3, GL_FLOAT, false, 3 * Float.BYTES, 0);
        glEnableVertexAttribArray(0);

        glBindVertexArray(0);
        glBindBuffer(GL_ARRAY_BUFFER, 0);

        program = createProgram();
    }

    public void render() {
        glUseProgram(program);
        glBindVertexArray(vao);
        glDrawArrays(GL_TRIANGLES, 0, 6);
        glBindVertexArray(0);
        glUseProgram(0);
    }

    public void destroy() {
        glDeleteProgram(program);
        glDeleteBuffers(vbo);
        glDeleteVertexArrays(vao);
        program = vao = vbo = 0;
    }

    // ---------------------------------------------------------------

    private static int createProgram() {
        int vs = compile(GL_VERTEX_SHADER,   loadResource("/shaders/triangle.vert"));
        int fs = compile(GL_FRAGMENT_SHADER, loadResource("/shaders/triangle.frag"));
        int p = glCreateProgram();
        glAttachShader(p, vs);
        glAttachShader(p, fs);
        glLinkProgram(p);
        if (glGetProgrami(p, GL_LINK_STATUS) == GL_FALSE) {
            String log = glGetProgramInfoLog(p);
            glDeleteProgram(p);
            throw new RuntimeException("Link failed:\n" + log);
        }
        glDeleteShader(vs);
        glDeleteShader(fs);
        return p;
    }

    private static int compile(int type, String src) {
        int s = glCreateShader(type);
        glShaderSource(s, src);
        glCompileShader(s);
        if (glGetShaderi(s, GL_COMPILE_STATUS) == GL_FALSE) {
            String log = glGetShaderInfoLog(s);
            glDeleteShader(s);
            throw new RuntimeException("Compile failed:\n" + log);
        }
        return s;
    }

    private static String loadResource(String path) {
        try (InputStream in = Face.class.getResourceAsStream(path)) {
            if (in == null) throw new RuntimeException("Missing shader resource: " + path);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read " + path, e);
        }
    }
}