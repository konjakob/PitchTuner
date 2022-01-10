package de.envire.jwankel.pitchtuner;
import android.app.Dialog;
import android.app.Fragment;
import android.os.Bundle;
import android.app.DialogFragment;
import android.Manifest;
import android.app.AlertDialog;
import android.content.DialogInterface;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

import android.widget.Toast;

public class PermissionDeclarationDialogFragment extends DialogFragment {

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        final Fragment parent = getParentFragment();
        return new AlertDialog.Builder(getActivity())
                .setMessage(R.string.need_permission_audio)
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        ActivityCompat.requestPermissions(getActivity(),
                                new String[]{Manifest.permission.RECORD_AUDIO},
                                MainActivity.PERMISSIONS_REQUEST_RECORD_AUDIO);
                    }
                })
                .setNegativeButton(android.R.string.cancel,
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Toast.makeText(getActivity(), R.string.audio_unavailable, Toast.LENGTH_SHORT).show();
                            }
                        })
                .create();
    }
}
