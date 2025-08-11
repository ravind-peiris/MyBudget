package com.example.mybudget

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2

class OnboardingAdapter(
    private val layouts: List<Int>,
    private val viewPager: ViewPager2
) : RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OnboardingViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(layouts[viewType], parent, false)
        return OnboardingViewHolder(view)
    }

    override fun onBindViewHolder(holder: OnboardingViewHolder, position: Int) {
        when (position) {
            0 -> {
                val btnNext = holder.itemView.findViewById<Button>(com.example.mybudget.R.id.btn_next_1)
                btnNext?.setOnClickListener { viewPager.currentItem = 1 }
            }
            1 -> {
                val btnNext = holder.itemView.findViewById<Button>(com.example.mybudget.R.id.btn_next_2)
                btnNext?.setOnClickListener { viewPager.currentItem = 2 }
            }
            // The Get Started button is handled in the Activity
        }
    }

    override fun getItemCount(): Int = layouts.size

    override fun getItemViewType(position: Int): Int = position

    class OnboardingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
}
