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

import android.os.Bundle;

import java.util.HashMap;
import java.util.Map;

public class registrarse extends AppCompatActivity {
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private FirebaseAnalytics oFirebaseAnalytics;
    private FirebaseAuth oFirebaseAuth;
    private static final String TAG = "EmailPassword";

    @Override
    public void onStart(){
        super.onStart();
        FirebaseUser currentUser = oFirebaseAuth.getCurrentUser();
        if(currentUser != null){
            reload();
        }
    }
    private void reload(){}

    private void crearRegistro () {
        EditText correo1 = findViewById(R.id.txtRcorreo);
        EditText pass1 = findViewById(R.id.txtClave);
        oFirebaseAuth.createUserWithEmailAndPassword(String.valueOf(correo1.getText()), String.valueOf(pass1.getText()))
                .addOnCompleteListener(registrarse.this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "createUserWithEmail:success");
                            FirebaseUser user = oFirebaseAuth.getCurrentUser();
                            updateUI(user);
                            Toast.makeText(registrarse.this,
                                    "usuario ha sido creado",
                                    Toast.LENGTH_LONG).show();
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

        Map<String,Object> user = new HashMap<>();
        user.put("Nombre",String.valueOf(txtNombre.getText()));
        user.put("Rut",String.valueOf(txtRut.getText()));
        user.put("Correo",String.valueOf(txtCorreo.getText()));
        user.put("Clave",String.valueOf(txtClave.getText()));
        db.collection("usuarios")
                .add(user)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        Log.d(TAG,"DocumentSnapshot added with ID: " + documentReference.getId());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG,"Error cargando documento",e);
                    }
                });
    }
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
                crearUsuario();
            }
        });


}}