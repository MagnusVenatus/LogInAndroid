package com.applogin.loginapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.util.Log;
import android.widget.Button;
import android.os.Bundle;
import android.widget.TextView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

public class principal extends AppCompatActivity {
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private static final String TAG = "EmailPassword";
    @Override

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_principal);

        verUsuario();

        this.setTitle(getUsuarioActual());

        Button bntCerrarS = findViewById(R.id.btnCerrar);
        bntCerrarS.setOnClickListener(view -> {
            cerrarSesion();
            onBackPressed();
        });
    }
    public void cerrarSesion(){
        FirebaseAuth.getInstance().signOut();
    }
    private String getUsuarioActual(){
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null){
            String name = user.getDisplayName();
            String uid = user.getUid();
        }
        return user.getEmail();
    }
    private void verUsuario() {
        TextView datos = findViewById(R.id.lblver);

        db.collection("usuarios")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            StringBuilder texto = new StringBuilder(); // StringBuilder para concadenar facil

                            for (QueryDocumentSnapshot document : task.getResult()) {
                                String nombre = document.getString("Nombre");
                                String rut = document.getString("Rut");
                                String correo = document.getString("Correo");
                                String clave = document.getString("Clave");

                                // Validacion campos nulos
                                if (nombre != null && rut != null && correo != null && clave != null) {
                                    texto.append("Nombre: ").append(nombre)
                                            .append("\nRut: ").append(rut)
                                            .append("\nCorreo: ").append(correo)
                                            .append("\nContraseña: ").append(clave)
                                            .append("\n\n");
                                } else {
                                    Log.w(TAG, "Documento con campos nulos: " + document.getId());
                                }
                            }

                            datos.setText(texto.toString());
                        } else {
                            Log.w(TAG, "Error getting documents.", task.getException());
                        }
                    }
                });
    }
}