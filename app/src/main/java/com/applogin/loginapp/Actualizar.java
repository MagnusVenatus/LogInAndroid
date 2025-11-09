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
import com.google.firebase.firestore.QueryDocumentSnapshot;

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
            onBackPressed();
            finish();
        });

        Button btnVolver = findViewById(R.id.btnVolver);
        btnVolver.setOnClickListener(view -> {
            Intent intent = new Intent(Actualizar.this,principal.class);
            startActivity(intent);
            finish();
        });
    }
    public void actualizar(){
        EditText txtNombre = findViewById(R.id.txtActnombre);
        EditText txtRut = findViewById(R.id.txtActrut);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "No hay usuario autenticado", Toast.LENGTH_SHORT).show();
            return;
        }

        String correoActual = currentUser.getEmail();

        db.collection("usuarios")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        boolean encontrado = false;

                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String correo = document.getString("Correo");
                            if (correo != null && correo.equalsIgnoreCase(correoActual)) {
                                encontrado = true;

                                Map<String, Object> userUpdate = new HashMap<>();
                                userUpdate.put("Nombre", txtNombre.getText().toString());
                                userUpdate.put("Rut", txtRut.getText().toString());
                                userUpdate.put("Correo", correoActual);

                                db.collection("usuarios").document(document.getId())
                                        .update(userUpdate)
                                        .addOnSuccessListener(aVoid ->
                                                Toast.makeText(this, "Usuario actualizado correctamente", Toast.LENGTH_SHORT).show()
                                        )
                                        .addOnFailureListener(e ->
                                                Toast.makeText(this, "Error al actualizar usuario", Toast.LENGTH_SHORT).show()
                                        );
                                break;
                            }
                        }

                        if (!encontrado) {
                            Toast.makeText(this, "No se encontró el usuario en la base de datos", Toast.LENGTH_SHORT).show();
                        }

                    } else {
                        Toast.makeText(this, "Error al acceder a la base de datos", Toast.LENGTH_SHORT).show();
                    }
                });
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