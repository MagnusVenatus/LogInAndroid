package com.applogin.loginapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {
    private FirebaseAnalytics oFirebaseAnalytic;
    private FirebaseAuth mAuth;
    private  static  final  String TAG = "EmailPassword";
    @Override
    public void onStart(){
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if(currentUser != null){
            reload();
        }
    }
    private void updateUI(FirebaseUser user){}
    private  void reload(){}

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        oFirebaseAnalytic = FirebaseAnalytics.getInstance(this);
        Bundle bundle = new Bundle();
        bundle.putString("Mensaje","Entro_al_log");
        oFirebaseAnalytic.logEvent("pantalla_de_logeo",bundle);
        this.setTitle("Inicio de Sesión");
        EditText txtC = findViewById(R.id.txtCorreo),txtP= findViewById(R.id.txtClave);
        mAuth = FirebaseAuth.getInstance();

        Button btn = findViewById(R.id.btnIr);
        btn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v){
                EditText correo = findViewById(R.id.txtCorreo);
                EditText pass = findViewById(R.id.txtClave);
                ingresar(String.valueOf(correo.getText()),String.valueOf(pass.getText()));
            }
        });
        Button btnRegistrar = findViewById(R.id.btnRegistrarse);
        btnRegistrar.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v2){
                Intent intent = new Intent(MainActivity.this,registrarse.class);
                startActivity(intent);
            }
        });

    }
    private void ingresar(String email, String password){
        mAuth.signInWithEmailAndPassword(email,password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task){
                        if (task.isSuccessful()){
                            Log.d(TAG,"signInWithEmail:success");
                            FirebaseUser user = mAuth.getCurrentUser();
                            updateUI(user);
                            Intent intent = new Intent(MainActivity.this,principal.class);
                            startActivity(intent);
                        } else {
                            Log.w(TAG,"signInWithEmail:failure",task.getException());
                            Toast.makeText(MainActivity.this,"Credenciales Incorrectas",
                                    Toast.LENGTH_LONG).show();
                            updateUI(null);
                        }
                    }

                });
    }
}