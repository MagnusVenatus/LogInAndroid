package com.applogin.loginapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class registrarse extends AppCompatActivity {
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private FirebaseAnalytics oFirebaseAnalytics;
    private FirebaseAuth oFirebaseAuth;
    private static final String TAG = "EmailPassword";

    @Override

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registrarse);
        oFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
        Bundle bundle = new Bundle();
        bundle.putString("Mensaje", "Entro_al_Registro");
        oFirebaseAnalytics.logEvent("Formulario_registro", bundle);
        this.setTitle("Formulario Registro");

        oFirebaseAuth = FirebaseAuth.getInstance();
        Button btnReg = findViewById(R.id.btnRegistrar);

        btnReg.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                crearRegistro();
            }
        });

}
    private void crearRegistro () {
        EditText correo1 = findViewById(R.id.txtRcorreo);
        EditText pass1 = findViewById(R.id.txtRclave);

        String correo = correo1.getText().toString().trim();
        String clave = pass1.getText().toString().trim();

        if (correo.isEmpty() || clave.isEmpty()) {
            Toast.makeText(this, "Debe completar todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        oFirebaseAuth.createUserWithEmailAndPassword(String.valueOf(correo1.getText()), String.valueOf(pass1.getText()))
                .addOnCompleteListener(registrarse.this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "createUserWithEmail:success");
                            FirebaseUser user = oFirebaseAuth.getCurrentUser();
                            Toast.makeText(registrarse.this,
                                    "usuario ha sido creado",
                                    Toast.LENGTH_LONG).show();
                            crearUsuario();
                            updateUI(user);
                            onBackPressed();
                        } else {
                            Log.w(TAG, "createUserWithEmail:failure", task.getException());
                            Toast.makeText(registrarse.this, "Fallo la Autenticación",
                                    Toast.LENGTH_LONG).show();
                            Toast.makeText(registrarse.this, "introduzca correctamente los parametros",
                                    Toast.LENGTH_LONG).show();
                            updateUI(null);
                            correo1.requestFocus();
                        }
                    }
                });
    }
    private void updateUI(FirebaseUser user){
    }

    private void crearUsuario(){
        EditText txtNombre = findViewById(R.id.txtRnombre);
        EditText txtRut = findViewById(R.id.txtRrut);
        EditText txtCorreo = findViewById(R.id.txtRcorreo);
        EditText txtClave = findViewById(R.id.txtRclave);

        String correo = txtCorreo.getText().toString().trim();

        if (correo.isEmpty()) {
            Toast.makeText(this, "Debe ingresar un correo", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("usuarios")
                .whereEqualTo("Correo", correo)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (!task.getResult().isEmpty()) {
                            Toast.makeText(this, "Ese correo ya está registrado", Toast.LENGTH_SHORT).show();
                        } else {
                            // Paso 2: Crear usuario si el correo no existe
                            Map<String, Object> user = new HashMap<>();
                            user.put("Nombre", txtNombre.getText().toString());
                            user.put("Rut", txtRut.getText().toString());
                            user.put("Correo", correo);
                            user.put("Clave", txtClave.getText().toString());

                            db.collection("usuarios")
                                    .add(user)
                                    .addOnSuccessListener(ref -> {
                                        Toast.makeText(this, "Usuario registrado correctamente", Toast.LENGTH_SHORT).show();
                                        Log.d(TAG, "Usuario creado con ID: " + ref.getId());
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(this, "Error al registrar usuario", Toast.LENGTH_SHORT).show();
                                        Log.w(TAG, "Error creando documento", e);
                                    });
                        }
                    } else {
                        Toast.makeText(this, "Error accediendo a la base de datos", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}