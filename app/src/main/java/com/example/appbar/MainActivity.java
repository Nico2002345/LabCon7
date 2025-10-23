package com.example.appbar;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    private EditText etRemitente, etDestino, etPeso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Configurar la Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle("Envío de Encomiendas");
        }

        // Referencias a los campos
        etRemitente = findViewById(R.id.etRemitente);
        etDestino = findViewById(R.id.etDestino);
        etPeso = findViewById(R.id.etPeso);

        // Botón de compartir
        Button btnShare = findViewById(R.id.btnShare);
        btnShare.setOnClickListener(v -> compartirFormulario());
    }

    // Inflar el menú en la barra superior
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    // Acciones al seleccionar los ítems del menú
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_ver_envio) {
            mostrarDetallesEnvio();
            return true;

        } else if (id == R.id.action_notificar) {
            Toast.makeText(this, "Notificación creada correctamente", Toast.LENGTH_SHORT).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // Método para mostrar detalles en un AlertDialog
    private void mostrarDetallesEnvio() {
        String remitente = etRemitente.getText().toString();
        String destino = etDestino.getText().toString();
        String peso = etPeso.getText().toString();

        if (remitente.isEmpty() || destino.isEmpty() || peso.isEmpty()) {
            Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show();
        } else {
            String info = "📦 Características del envío:\n\n" +
                    "Remitente: " + remitente + "\n" +
                    "Destino: " + destino + "\n" +
                    "Peso: " + peso + " kg";

            new AlertDialog.Builder(this)
                    .setTitle("Detalles del Envío")
                    .setMessage(info)
                    .setPositiveButton("Aceptar", null)
                    .show();
        }
    }

    // Método para crear y compartir un archivo con los datos
    private void compartirFormulario() {
        String remitente = etRemitente.getText().toString();
        String destino = etDestino.getText().toString();
        String peso = etPeso.getText().toString();

        if (remitente.isEmpty() || destino.isEmpty() || peso.isEmpty()) {
            Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        String datos = "Formulario de envío:\n\n" +
                "Remitente: " + remitente + "\n" +
                "Destino: " + destino + "\n" +
                "Peso: " + peso + " kg";

        try {
            // Crear un archivo temporal en el almacenamiento interno
            File archivo = new File(getCacheDir(), "envio.txt");
            FileOutputStream fos = new FileOutputStream(archivo);
            fos.write(datos.getBytes());
            fos.close();

            // Obtener la URI usando FileProvider
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setType("text/plain");

            // 🔹 Asegúrate de que este "authority" coincida con el de tu Manifest
            sendIntent.putExtra(Intent.EXTRA_STREAM,
                    FileProvider.getUriForFile(this, getPackageName() + ".provider", archivo));

            sendIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            sendIntent.putExtra(Intent.EXTRA_SUBJECT, "Detalles del envío");
            sendIntent.putExtra(Intent.EXTRA_TEXT, "Adjunto los detalles del envío en un archivo .txt");

            // Mostrar el selector de apps
            startActivity(Intent.createChooser(sendIntent, "Compartir formulario"));
        } catch (IOException e) {
            Toast.makeText(this, "Error al generar el archivo", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}
