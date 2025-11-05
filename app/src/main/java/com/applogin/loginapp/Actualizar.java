package com.applogin.loginapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class Actualizar extends AppCompatActivity {
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private static final String TAG = "EmailPassword";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_actualizar);


        Button btnActualizar = findViewById(R.id.btnAct);
        btnActualizar.setOnClickListener(view -> {
            actualizar();
        });

        Button btnVolver = findViewById(R.id.btnVolver);
        btnVolver.setOnClickListener(view -> {
            Intent intent = new Intent(Actualizar.this,principal.class);
            startActivity(intent);
        });
    }
    public void actualizar(){
        EditText txtNombre = findViewById(R.id.txtActnombre);
        EditText txtRut = findViewById(R.id.txtActrut);
        Map<String, Object> user = new HashMap<>();
        user.put("Nombre", String.valueOf(txtNombre.getText()));
        user.put("Rut",String.valueOf(txtRut.getText()));
        user.put("Correo", getUsuarioActual());
        db.collection("usuarios").document(getUsuarioActual()).set(user);
        Toast.makeText(this,"Usuario Actualizado",Toast.LENGTH_SHORT).show();
    }
    private String getUsuarioActual(){
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null){
            String name = user.getDisplayName();
            String uid = user.getUid();
        }
        return user.getEmail();
    }
}