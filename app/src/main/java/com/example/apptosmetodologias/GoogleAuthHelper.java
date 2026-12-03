package com.example.apptosmetodologias;

import android.app.Activity;
import android.os.CancellationSignal;

import androidx.core.content.ContextCompat;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialCancellationException;
import androidx.credentials.exceptions.GetCredentialException;

import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException;

public class GoogleAuthHelper {

    public interface Callback {
        void onExito(String email, String nombre, String apellido);
        void onError(boolean cancelado);
    }

    public static void iniciarSesion(Activity activity, Callback callback) {
        GetSignInWithGoogleOption option = new GetSignInWithGoogleOption.Builder(
                activity.getString(R.string.default_web_client_id)).build();
        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build();

        CredentialManager.create(activity).getCredentialAsync(
                activity,
                request,
                new CancellationSignal(),
                ContextCompat.getMainExecutor(activity),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse result) {
                        Credential cred = result.getCredential();
                        if (cred instanceof CustomCredential
                                && GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                                .equals(cred.getType())) {
                            GoogleIdTokenCredential g = GoogleIdTokenCredential
                                    .createFrom(((CustomCredential) cred).getData());
                            String email = g.getId().toLowerCase();
                            String nombre = g.getGivenName();
                            String apellido = g.getFamilyName();
                            if (nombre == null || nombre.isEmpty()) {
                                nombre = g.getDisplayName() != null
                                        ? g.getDisplayName() : email.split("@")[0];
                            }
                            if (apellido == null) apellido = "";
                            callback.onExito(email, nombre, apellido);
                        } else {
                            callback.onError(false);
                        }
                    }

                    @Override
                    public void onError(GetCredentialException e) {
                        callback.onError(e instanceof GetCredentialCancellationException);
                    }
                });
    }
}