package com.example.sensorjuego;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;

public class SensorJuego extends ApplicationAdapter {
    private ShapeRenderer renderizador;
    private float sombraX, sombraY;
    private float radioSombra = 35f;
    private Array<ObjetoSilueta> siluetas;
    private Array<ObjetoLuz> luces;
    private boolean juegoIniciado = false;
    private float anchoPantalla, altoPantalla;
    private float tiempoAnim = 0f;
    private Array<Particula> particulas;
    private int puntuacion = 0;
    private float tiempoJuego = 0f;

    private class ObjetoSilueta {
        Rectangle rect;
        Color color;
        float escala = 1f;
        float rotacion = 0f;

        ObjetoSilueta(float x, float y, Color color) {
            this.rect = new Rectangle(x, y, 60, 60);
            this.color = color;
        }
    }

    private class ObjetoLuz {
        Circle circulo;
        Color color;
        float pulso = 0f;

        ObjetoLuz(float x, float y, Color color) {
            this.circulo = new Circle(x, y, 40);
            this.color = color;
        }
    }

    private class Particula {
        float x, y;
        float velocidadX, velocidadY;
        Color color;
        float vida = 1f;
        float tamaño;

        Particula(float x, float y, Color color) {
            this.x = x;
            this.y = y;
            this.color = color.cpy();
            this.tamaño = MathUtils.random(3f, 8f);
            float angulo = MathUtils.random(0f, MathUtils.PI2);
            float velocidad = MathUtils.random(50f, 150f);
            this.velocidadX = MathUtils.cos(angulo) * velocidad;
            this.velocidadY = MathUtils.sin(angulo) * velocidad;
        }

        void actualizar(float delta) {
            x += velocidadX * delta;
            y += velocidadY * delta;
            velocidadY -= 200f * delta;
            vida -= delta * 1.5f;
        }
    }

    @Override
    public void create() {
        renderizador = new ShapeRenderer();
        anchoPantalla = Gdx.graphics.getWidth();
        altoPantalla = Gdx.graphics.getHeight();
        sombraX = anchoPantalla / 2f;
        sombraY = altoPantalla / 2f;

        siluetas = new Array<>();
        Color[] coloresSiluetas = {
            new Color(0.3f, 0.7f, 1f, 1f),
            new Color(1f, 0.4f, 0.7f, 1f),
            new Color(0.5f, 1f, 0.5f, 1f),
            new Color(1f, 0.7f, 0.3f, 1f),
            new Color(0.7f, 0.5f, 1f, 1f)
        };

        for (int i = 0; i < 5; i++) {
            float x = MathUtils.random(80f, anchoPantalla - 140f);
            float y = MathUtils.random(80f, altoPantalla - 140f);
            siluetas.add(new ObjetoSilueta(x, y, coloresSiluetas[i]));
        }

        luces = new Array<>();
        luces.add(new ObjetoLuz(MathUtils.random(100f, anchoPantalla - 100f),
            MathUtils.random(100f, altoPantalla - 100f),
            new Color(1f, 0.2f, 0.2f, 1f)));
        luces.add(new ObjetoLuz(MathUtils.random(100f, anchoPantalla - 100f),
            MathUtils.random(100f, altoPantalla - 100f),
            new Color(1f, 0.2f, 0.2f, 1f)));

        particulas = new Array<>();
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        tiempoAnim += delta;

        if (!juegoIniciado && Gdx.input.justTouched()) {
            juegoIniciado = true;
            tiempoJuego = 0f;
        }

        ScreenUtils.clear(0.05f, 0.05f, 0.15f, 1);

        if (juegoIniciado) {
            tiempoJuego += delta;

            float accelX = Gdx.input.getAccelerometerX();
            float accelY = Gdx.input.getAccelerometerY();

            float umbral = 0.2f;
            if (Math.abs(accelX) < umbral) accelX = 0;
            if (Math.abs(accelY) < umbral) accelY = 0;

            float sensibilidad = 8f;
            sombraX -= accelX * sensibilidad;
            sombraY += accelY * sensibilidad;

            sombraX = Math.max(radioSombra, Math.min(anchoPantalla - radioSombra, sombraX));
            sombraY = Math.max(radioSombra, Math.min(altoPantalla - radioSombra, sombraY));

            for (int i = particulas.size - 1; i >= 0; i--) {
                Particula p = particulas.get(i);
                p.actualizar(delta);
                if (p.vida <= 0) {
                    particulas.removeIndex(i);
                }
            }
        }

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        renderizador.begin(ShapeRenderer.ShapeType.Filled);

        if (!juegoIniciado) {
            renderizador.setColor(0.1f, 0.1f, 0.2f, 0.9f);
            float panelW = anchoPantalla - 100;
            float panelH = 300;
            float panelX = 50;
            float panelY = altoPantalla / 2f - panelH / 2f;
            renderizador.rect(panelX, panelY, panelW, panelH);

            renderizador.setColor(0.3f, 0.7f, 1f, 0.8f);
            float grosorBorde = 4;
            renderizador.rect(panelX, panelY, panelW, grosorBorde);
            renderizador.rect(panelX, panelY + panelH - grosorBorde, panelW, grosorBorde);
            renderizador.rect(panelX, panelY, grosorBorde, panelH);
            renderizador.rect(panelX + panelW - grosorBorde, panelY, grosorBorde, panelH);

            float pulso = (MathUtils.sin(tiempoAnim * 3f) + 1f) / 2f;
            renderizador.setColor(0.5f + pulso * 0.5f, 0.7f + pulso * 0.3f, 1f, 1f);
            renderizador.circle(anchoPantalla / 2f, panelY + panelH - 80, 50 + pulso * 10);

            float indicadorY = panelY + 80;
            renderizador.setColor(1f, 0.7f, 0.3f, 0.5f + pulso * 0.5f);
            renderizador.circle(anchoPantalla / 2f, indicadorY, 40 + pulso * 15);
            renderizador.setColor(1f, 0.9f, 0.5f, 1f);
            renderizador.circle(anchoPantalla / 2f, indicadorY, 25);

            Gdx.app.log("INSTRUCCIONES", "¡TOCA PARA COMENZAR! Inclina tu dispositivo para mover la sombra");
        } else {
            renderizador.setColor(0.2f, 0.2f, 0.3f, 0.3f);
            renderizador.circle(sombraX, sombraY, radioSombra + 10);

            renderizador.setColor(0.1f, 0.1f, 0.15f, 0.8f);
            renderizador.circle(sombraX, sombraY, radioSombra + 5);
            renderizador.setColor(0.05f, 0.05f, 0.1f, 1f);
            renderizador.circle(sombraX, sombraY, radioSombra);

            float brillo = (MathUtils.sin(tiempoAnim * 4f) + 1f) / 2f;
            renderizador.setColor(0.3f, 0.3f, 0.5f, 0.5f + brillo * 0.3f);
            renderizador.circle(sombraX, sombraY, radioSombra * 0.4f);

            for (ObjetoSilueta silueta : siluetas) {
                silueta.escala = 1f + MathUtils.sin(tiempoAnim * 2f + silueta.rect.x) * 0.05f;
                silueta.rotacion += delta * 20f;

                renderizador.setColor(0, 0, 0, 0.3f);
                renderizador.rect(silueta.rect.x + 5, silueta.rect.y - 5,
                    silueta.rect.width * silueta.escala,
                    silueta.rect.height * silueta.escala);

                renderizador.setColor(silueta.color);
                renderizador.rect(silueta.rect.x, silueta.rect.y,
                    silueta.rect.width * silueta.escala,
                    silueta.rect.height * silueta.escala);

                Color brilloBorde = silueta.color.cpy();
                brilloBorde.a = 0.5f;
                renderizador.setColor(brilloBorde);
                renderizador.rect(silueta.rect.x - 2, silueta.rect.y - 2,
                    silueta.rect.width * silueta.escala + 4,
                    silueta.rect.height * silueta.escala + 4);
            }

            for (ObjetoLuz luz : luces) {
                luz.pulso += delta * 3f;
                float factorPulso = (MathUtils.sin(luz.pulso) + 1f) / 2f;
                float radioActual = luz.circulo.radius + factorPulso * 15f;

                renderizador.setColor(luz.color.r, luz.color.g, luz.color.b, 0.2f);
                renderizador.circle(luz.circulo.x, luz.circulo.y, radioActual + 20);

                renderizador.setColor(luz.color.r, luz.color.g, luz.color.b, 0.4f);
                renderizador.circle(luz.circulo.x, luz.circulo.y, radioActual + 10);

                renderizador.setColor(luz.color);
                renderizador.circle(luz.circulo.x, luz.circulo.y, radioActual);

                renderizador.setColor(1f, 1f, 1f, 0.8f);
                renderizador.circle(luz.circulo.x, luz.circulo.y, radioActual * 0.5f);
            }

            for (Particula p : particulas) {
                p.color.a = p.vida;
                renderizador.setColor(p.color);
                renderizador.circle(p.x, p.y, p.tamaño * p.vida);
            }

            Circle circuloSombra = new Circle(sombraX, sombraY, radioSombra);

            for (int i = siluetas.size - 1; i >= 0; i--) {
                if (Intersector.overlaps(circuloSombra, siluetas.get(i).rect)) {
                    ObjetoSilueta silueta = siluetas.get(i);
                    for (int j = 0; j < 15; j++) {
                        particulas.add(new Particula(
                            silueta.rect.x + silueta.rect.width / 2f,
                            silueta.rect.y + silueta.rect.height / 2f,
                            silueta.color
                        ));
                    }
                    siluetas.removeIndex(i);
                    puntuacion += 100;
                }
            }

            for (ObjetoLuz luz : luces) {
                if (Intersector.overlaps(circuloSombra, luz.circulo)) {
                    for (int j = 0; j < 20; j++) {
                        particulas.add(new Particula(sombraX, sombraY, luz.color));
                    }
                    sombraX = anchoPantalla / 2f;
                    sombraY = altoPantalla / 2f;
                    puntuacion = Math.max(0, puntuacion - 50);
                }
            }

            renderizador.setColor(0.3f, 0.7f, 1f, 0.8f);
            renderizador.rect(20, altoPantalla - 60, 200, 40);
            renderizador.setColor(0.5f, 1f, 0.5f, 1f);
            float anchoBarra = (puntuacion / 500f) * 200f;
            renderizador.rect(20, altoPantalla - 60, Math.min(anchoBarra, 200), 40);
        }

        renderizador.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    @Override
    public void dispose() {
        renderizador.dispose();
    }
}
