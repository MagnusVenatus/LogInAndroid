package com.applogin.loginapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.content.Intent;
import android.util.Log;
import android.widget.Button;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

public class principal extends AppCompatActivity {
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private FirebaseAuth oFirebaseAuth ;
    private static final String TAG = "EmailPassword";
    @Override
    public void onStart(){
        super.onStart();
        FirebaseUser currentUser = oFirebaseAuth.getCurrentUser();
        if (currentUser !=null){
            reload();
        }
    }
    private void reload(){}

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_principal);

        oFirebaseAuth = FirebaseAuth.getInstance();
        verUsuario();

        this.setTitle(getUsuarioActual());

        Button bntCerrarS = findViewById(R.id.btnCerrar);
        bntCerrarS.setOnClickListener(view -> {
            cerrarSesion();
            onBackPressed();
        });

        Button btnBorrar = findViewById(R.id.btnBorrar);
        btnBorrar.setOnClickListener(view -> {
            borrarUsuario();
        });

        Button btnAct = findViewById(R.id.btnActualizar);
        btnAct.setOnClickListener(view -> {
            Intent intent = new Intent(principal.this,Actualizar.class);
            startActivity(intent);
        });
    }


    public void cerrarSesion(){
        FirebaseAuth.getInstance().signOut();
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
    private void borrarUsuario() {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar eliminación")
                .setMessage("¿Está seguro de que desea borrar su usuario?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    // Pedir correo
                    final EditText inputCorreo = new EditText(this);
                    inputCorreo.setHint("Ingrese su correo registrado");

                    new AlertDialog.Builder(this)
                            .setTitle("Confirmar usuario")
                            .setMessage("Por favor, ingrese su correo para confirmar la eliminación:")
                            .setView(inputCorreo)
                            .setPositiveButton("Borrar", (dialog2, which2) -> {
                                String correoIngresado = inputCorreo.getText().toString().trim();

                                if (correoIngresado.isEmpty()) {
                                    Toast.makeText(this, "Debe ingresar un correo válido", Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                // Validar solo cuenta actual
                                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                                if (user == null || !user.getEmail().equalsIgnoreCase(correoIngresado)) {
                                    Toast.makeText(this, "Solo puede borrar su propia cuenta", Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                // Buscar y eliminar por correo
                                db.collection("usuarios")
                                        .whereEqualTo("Correo", correoIngresado)
                                        .limit(1)
                                        .get()
                                        .addOnCompleteListener(task -> {
                                            if (task.isSuccessful() && !task.getResult().isEmpty()) {
                                                for (QueryDocumentSnapshot document : task.getResult()) {
                                                    db.collection("usuarios")
                                                            .document(document.getId())
                                                            .delete()
                                                            .addOnSuccessListener(aVoid -> {
                                                                if (user != null) {
                                                                    user.delete()
                                                                            .addOnSuccessListener(aVoid2 -> {
                                                                                Toast.makeText(this, "Usuario eliminado correctamente", Toast.LENGTH_SHORT).show();
                                                                                verUsuario();
                                                                                FirebaseAuth.getInstance().signOut();
                                                                                Intent intent = new Intent(principal.this, MainActivity.class);
                                                                                startActivity(intent);
                                                                                finish();
                                                                            })
                                                                            .addOnFailureListener(e -> {
                                                                                if (e instanceof FirebaseAuthRecentLoginRequiredException) {
                                                                                    Toast.makeText(this, "Debe volver a iniciar sesión para eliminar su cuenta", Toast.LENGTH_LONG).show();
                                                                                } else {
                                                                                    Toast.makeText(this, "Error al eliminar de Authentication", Toast.LENGTH_SHORT).show();
                                                                                    Log.e("BORRAR_USUARIO", "Error eliminando de Auth", e);
                                                                                }
                                                                            });
                                                                } else {
                                                                    Toast.makeText(this, "No se encontró un usuario con ese correo", Toast.LENGTH_SHORT).show();
                                                                }
                                                            })
                                                            .addOnFailureListener(e ->
                                                                    Toast.makeText(this, "Error al eliminar usuario", Toast.LENGTH_SHORT).show()
                                                            );
                                                }
                                            } else {
                                                Toast.makeText(this, "No se encontró un usuario con ese correo", Toast.LENGTH_SHORT).show();
                                            }
                                        });
                            })
                            .setNegativeButton("Cancelar", null)
                            .show();
                })
                .setNegativeButton("No", null)
                .show();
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