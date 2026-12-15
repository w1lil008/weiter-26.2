package com.weiter;

import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL45C;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.glfw.GLFW;

/**
 * A hidden OpenGL 4.6 context for Voxy's own renderer, current on the render thread for the whole game.
 * The game itself renders through Vulkan and never touches OpenGL, so the context stays current; Voxy's
 * GL code runs on it unchanged and shares its output with Vulkan through {@link Interop}.
 */
public final class GlContext {

    private static long window;
    private static long context;
    private static GLCapabilities capabilities;
    private static boolean amd;

    private GlContext() {
    }

    public static boolean ready() {
        return capabilities != null;
    }

    /**
     * AMD's driver (issue #3, RX 6500 XT): crashes on shared depth images and packed depth-stencil HiZ, and its
     * cross-API semaphores time out. VoxyFrame takes the workaround path then. {@code -Dweiter.amdPath} forces it either way.
     */
    public static boolean amd() {
        return amd;
    }

    /** Creates the context (main thread, after the game's window exists). False when OpenGL 4.6 or interop is missing. */
    public static boolean create() {
        // 26.2: the game's window is GLFW's (Vulkan, no client API); this one is hidden and only carries the GL
        // context. With Ixeris, glfwCreateWindow is forwarded to the main thread by Ixeris' own GLFW patch, while
        // glfwMakeContextCurrent runs here, so the context is current on the render thread as Voxy needs.
        GLFW.glfwDefaultWindowHints();
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CLIENT_API, GLFW.GLFW_OPENGL_API);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_CREATION_API, GLFW.GLFW_NATIVE_CONTEXT_API);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 4);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 6);
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE, GLFW.GLFW_OPENGL_CORE_PROFILE);
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_FORWARD_COMPAT, GLFW.GLFW_TRUE);
        window = GLFW.glfwCreateWindow(16, 16, "WEITER GL", 0L, 0L);
        GLFW.glfwDefaultWindowHints();
        context = window;
        if (window == 0L) {
            Weiter.LOGGER.error("WEITER: could not create an OpenGL 4.6 context, Voxy stays off");
            destroy();
            return false;
        }
        GLFW.glfwMakeContextCurrent(window);
        GLCapabilities caps = GL.createCapabilities();
        if (!Interop.glSupported(caps)) {
            Weiter.LOGGER.error("WEITER: the OpenGL driver can't share memory with Vulkan, Voxy stays off");
            destroy();
            return false;
        }
        // Same clip space as the game's device: Voxy reads isZZeroToOne from it.
        if (RenderSystem.getDevice().getDeviceInfo().isZZeroToOne()) {
            GL45C.glClipControl(GL45C.GL_LOWER_LEFT, GL45C.GL_ZERO_TO_ONE);
        }
        capabilities = caps;
        String vendor = String.valueOf(GL45C.glGetString(GL45C.GL_VENDOR));
        String forced = System.getProperty("weiter.amdPath");
        amd = forced != null ? Boolean.parseBoolean(forced) : vendor.contains("ATI") || vendor.contains("AMD");
        if (amd) {
            Weiter.LOGGER.info("WEITER: AMD path (local GL targets, CPU fence instead of shared semaphores)");
        }
        if (Boolean.getBoolean("weiter.glDebug")) {
            // Dev: every GL error with the Java stack that caused it.
            GL45C.glEnable(GL45C.GL_DEBUG_OUTPUT);
            GL45C.glEnable(GL45C.GL_DEBUG_OUTPUT_SYNCHRONOUS);
            GL45C.glDebugMessageCallback((source, type, id, severity, length, message, user) -> {
                if (type == GL45C.GL_DEBUG_TYPE_ERROR) {
                    Weiter.LOGGER.warn("WEITER GL: {}", org.lwjgl.opengl.GLDebugMessageCallback.getMessage(length, message),
                        new Throwable());
                }
            }, 0L);
        }
        Weiter.LOGGER.info("WEITER: OpenGL context {} on {}", GL45C.glGetString(GL45C.GL_VERSION),
            GL45C.glGetString(GL45C.GL_RENDERER));
        return true;
    }

    public static void destroy() {
        if (window != 0L) {
            GLFW.glfwMakeContextCurrent(0L);
            GL.setCapabilities(null);
            GLFW.glfwDestroyWindow(window);
            window = 0L;
            context = 0L;
        }
        capabilities = null;
    }
}
