package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import com.ddnsgeek.ilinpetar.hsltimetable.R;

public class AboutFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        var view = inflater.inflate(R.layout.fragment_about, container, false);
        ((TextView) view.findViewById(R.id.aboutVersion))
            .setText(getString(R.string.about_version, getString(R.string.versionName)));
        ((TextView) view.findViewById(R.id.aboutAuthor)).setText(R.string.about_author);
        ((TextView) view.findViewById(R.id.aboutCopyright))
            .setText(getString(R.string.about_copyright, getString(R.string.copyrightYear)));
        return view;
    }
}