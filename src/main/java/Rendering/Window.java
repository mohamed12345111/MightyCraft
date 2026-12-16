package Rendering;

import Rendering.Objects.Face;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.system.MemoryUtil.NULL;
import org.lwjgl.glfw.Callbacks;
public final class Window {
    private long window;
    private int width = 600;
    private int height = 800;
    protected Face face = new Face();
    public void run() {
        init();
        loop();
        cleanup();
    }

    private void init() {
        // Print GLFW errors to the console
        GLFWErrorCallback.createPrint(System.err).set();

        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }

        // Window configuration
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_TRUE); // Keep hidden until fully set up
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);

        // Create the window (800x600)
        window = glfwCreateWindow(width, height, "MightyCraft", NULL, NULL);
        if (window == NULL) {
            throw new RuntimeException("Failed to create the GLFW window");
        }

        // ESC key closes the window
        glfwSetKeyCallback(window, (handle, key, scancode, action, mods) -> {
            if (key == GLFW_KEY_ESCAPE && action == GLFW_PRESS) {
                glfwSetWindowShouldClose(handle, true);
            }
        });

        // Bind OpenGL context and enable v-sync
        glfwMakeContextCurrent(window);
        glfwSwapInterval(1);
        glfwShowWindow(window);

        // Critical: initialize OpenGL bindings
        GL.createCapabilities();


        glViewport(0, 0, width, height);
        face.init();
    }

    private void loop() {
        // Set clear color to a dark gray (feel free to modify)
        glClearColor(0.1f, 0.1f, 0.1f, 1.0f);

        while (!glfwWindowShouldClose(window)) {
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

            face.render();
            glfwSwapBuffers(window);
            glfwPollEvents();
        }
    }

    private void cleanup() {
        Callbacks.glfwFreeCallbacks(window);
        glfwDestroyWindow(window);
        glfwTerminate();
        glfwSetErrorCallback(null).free();
    }

    public static void main(String[] args) {
        new Window().run();
        System.out.println("Window opened successfully!");;
    }
}