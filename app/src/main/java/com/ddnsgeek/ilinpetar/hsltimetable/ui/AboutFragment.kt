package com.ddnsgeek.ilinpetar.hsltimetable.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.ddnsgeek.ilinpetar.hsltimetable.R

class AboutFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_about, container, false).apply {
            findViewById<TextView>(R.id.aboutVersion).text = getString(R.string.about_version, getString(R.string.versionName))
            findViewById<TextView>(R.id.aboutAuthor).setText(R.string.about_author)
            findViewById<TextView>(R.id.aboutCopyright).text = getString(R.string.about_copyright, getString(R.string.copyrightYear))
        }
}
