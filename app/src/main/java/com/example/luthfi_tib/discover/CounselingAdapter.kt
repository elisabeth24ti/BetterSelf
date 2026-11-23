package com.example.luthfi_tib.discover

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.example.luthfi_tib.R
import com.example.luthfi_tib.data.model.Counseling
import com.google.android.material.card.MaterialCardView

class CounselingAdapter(context: Context, private val dataSource: List<Counseling>) :
    ArrayAdapter<Counseling>(context, R.layout.item_counseling, dataSource) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_counseling, parent, false)

        val counseling = getItem(position)
        val tvName = view.findViewById<TextView>(R.id.tvDoctorName)
        val tvSchedule = view.findViewById<TextView>(R.id.tvDoctorSchedule)
        val card = view.findViewById<MaterialCardView>(R.id.cardCounseling)

        if (counseling != null) {
            tvName.text = counseling.name
            tvSchedule.text = counseling.schedule
            card.setCardBackgroundColor(Color.parseColor(counseling.backgroundColor))
        }

        return view
    }
}