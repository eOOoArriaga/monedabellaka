package com.mycompany.moneda3d;

import com.jogamp.opengl.*;
import com.jogamp.opengl.awt.GLJPanel;
import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.glu.GLUquadric;
import com.jogamp.opengl.util.FPSAnimator;
import com.jogamp.opengl.util.texture.Texture;
import com.jogamp.opengl.util.texture.TextureIO;

import javax.swing.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;

public class Moneda3D implements GLEventListener, KeyListener, MouseMotionListener {

    private GLU glu;
    private float rotacionY = 0.0f;
    private float velocidad = 0.0f;
    
    private float luzX = 0.0f;
    private float luzY = 0.0f;
    private int canvasWidth = 800;
    private int canvasHeight = 600;
    
    private Texture texturaCara;
    private Texture texturaCruz;

    public static void main(String[] args) {
        GLProfile profile = GLProfile.get(GLProfile.GL2);
        GLCapabilities capabilities = new GLCapabilities(profile);

        GLJPanel canvas = new GLJPanel(capabilities);
        Moneda3D moneda = new Moneda3D();
        
        canvas.addGLEventListener(moneda);
        canvas.addKeyListener(moneda);
        // 2. Registramos el listener del mouse
        canvas.addMouseMotionListener(moneda);

        canvas.setFocusable(true);
        canvas.requestFocusInWindow();

        JFrame frame = new JFrame("Moneda 3D - Luz Interactiva");
        frame.getContentPane().add(canvas);
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        canvas.requestFocus(); 
        FPSAnimator animator = new FPSAnimator(canvas, 60);
        animator.start();
    }

    @Override
    public void init(GLAutoDrawable drawable) {
        GL2 gl = drawable.getGL().getGL2();
        glu = new GLU();

        gl.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        gl.glEnable(GL2.GL_DEPTH_TEST);

        // --- ILUMINACIÓN ---
        gl.glEnable(GL2.GL_LIGHTING);
        gl.glEnable(GL2.GL_LIGHT0);

        // Configuración inicial de la luz (El color)
        float[] lightAmbient = {0.0f, 0.0f, 0.0f, 1.0f};
        float[] lightDiffuse = {1.0f, 1.0f, 1.0f, 1.0f};
        float[] lightSpecular = {1.0f, 1.0f, 1.0f, 1.0f}; // Brillo blanco fuerte

        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_AMBIENT, lightAmbient, 0);
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_DIFFUSE, lightDiffuse, 0);
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_SPECULAR, lightSpecular, 0);

        // Materiales (Metal brillante)
        float[] matSpecular = {1.0f, 0.8f, 0.2f, 0.1f};
        float[] matShininess = {128.0f}; // Entre más alto, más pequeño y nítido el brillo

        gl.glMaterialfv(GL2.GL_FRONT_AND_BACK, GL2.GL_SPECULAR, matSpecular, 0);
        gl.glMaterialfv(GL2.GL_FRONT_AND_BACK, GL2.GL_SHININESS, matShininess, 0);

        gl.glEnable(GL2.GL_COLOR_MATERIAL);
        gl.glColorMaterial(GL2.GL_FRONT_AND_BACK, GL2.GL_AMBIENT_AND_DIFFUSE);

        // Carga de texturas
        try {
            texturaCara = TextureIO.newTexture(new File("aguila.jpg"), true);
            texturaCruz = TextureIO.newTexture(new File("sol.jpg"), true);
        } catch (IOException e) {
            System.err.println("Error cargando texturas: " + e.getMessage());
        }
    }

    @Override
    public void display(GLAutoDrawable drawable) {
        GL2 gl = drawable.getGL().getGL2();
        gl.glClear(GL2.GL_COLOR_BUFFER_BIT | GL2.GL_DEPTH_BUFFER_BIT);

        gl.glLoadIdentity();
        glu.gluLookAt(0, 0, 6, 0, 0, 0, 0, 1, 0);

        // 3. ACTUALIZAR POSICIÓN DE LA LUZ EN CADA FRAME
        // La luz se mueve en X e Y según el mouse, Z fijo en 5 (frente a la moneda)
        float[] lightPos = {luzX, luzY, 5.0f, 1.0f}; 
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_POSITION, lightPos, 0);

        // --- Dibujar una esferita para saber dónde está la luz ---
        gl.glPushMatrix();
        gl.glDisable(GL2.GL_LIGHTING); // Apagar luz para que la esfera brille por sí sola
        gl.glTranslatef(luzX, luzY, 5.0f);
        gl.glColor3f(1f, 1f, 0f); // Amarillo
        glu.gluSphere(glu.gluNewQuadric(), 0.02, 10, 10);
        gl.glEnable(GL2.GL_LIGHTING); // Volver a prender luz para la moneda
        gl.glPopMatrix();
        // -------------------------------------------------------

        // Lógica de rotación de la moneda
        gl.glRotatef(rotacionY, 0.0f, 1.0f, 0.0f);
        rotacionY += velocidad;
        if(velocidad > 0) velocidad -= 0.05f;
        if(velocidad < 0) velocidad = 0;

        dibujarMoneda(gl);
    }

    private void dibujarMoneda(GL2 gl) {
        GLUquadric quadric = glu.gluNewQuadric();
        glu.gluQuadricTexture(quadric, true);
        glu.gluQuadricNormals(quadric, GLU.GLU_SMOOTH);

        float radio = 1.5f;
        float grosor = 0.2f;

        // CARA
        gl.glColor3f(1f, 1f, 1f);
        if(texturaCara != null) {
            gl.glEnable(GL2.GL_TEXTURE_2D);
            texturaCara.bind(gl);
        }
        gl.glPushMatrix();
        gl.glTranslatef(0, 0, grosor / 2);
        glu.gluDisk(quadric, 0, radio, 32, 1);
        gl.glPopMatrix();

        // CRUZ
        if(texturaCruz != null) {
            texturaCruz.bind(gl);
        }
        gl.glPushMatrix();
        gl.glTranslatef(0, 0, -grosor / 2);
        gl.glRotatef(180, 0, 1, 0);
        glu.gluDisk(quadric, 0, radio, 32, 1);
        gl.glPopMatrix();

        // CANTO (Borde)
        gl.glDisable(GL2.GL_TEXTURE_2D);
        gl.glColor3f(0.5f, 0.5f, 0.5f); // Dorado brillante
        gl.glPushMatrix();
        gl.glTranslatef(0, 0, -grosor / 2);
        glu.gluCylinder(quadric, radio, radio, grosor, 32, 1);
        gl.glPopMatrix();
        
        glu.gluDeleteQuadric(quadric);
    }

    @Override
    public void reshape(GLAutoDrawable drawable, int x, int y, int width, int height) {
        canvasWidth = width;
        canvasHeight = height;
        GL2 gl = drawable.getGL().getGL2();
        if (height <= 0) height = 1;
        gl.glViewport(0, 0, width, height);
        gl.glMatrixMode(GL2.GL_PROJECTION);
        gl.glLoadIdentity();
        glu.gluPerspective(45.0, (float) width / height, 1.0, 20.0);
        gl.glMatrixMode(GL2.GL_MODELVIEW);
        gl.glLoadIdentity();
    }

    // --- MOUSE MOTION LISTENER ---
    @Override
    public void mouseMoved(MouseEvent e) {
        // Convertir coordenadas de pantalla (0 a 800) a coordenadas de mundo (-5 a 5 aprox)
        float x = e.getX();
        float y = e.getY();
        
        // Mapeo simple: Centro de pantalla es (0,0)
        luzX = (x / canvasWidth - 0.5f) * 1.1f; // Rango de -5 a 5 en X
        luzY = -(y / canvasHeight - 0.5f) * 0.85f; // Rango invertido en Y
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseMoved(e); // Funciona igual si arrastras o solo mueves
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            velocidad = 20.0f;
        }
        if (e.getKeyCode() == KeyEvent.VK_LEFT) rotacionY -= 5.0f;
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) rotacionY += 5.0f;
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}
    @Override public void dispose(GLAutoDrawable drawable) {}
}