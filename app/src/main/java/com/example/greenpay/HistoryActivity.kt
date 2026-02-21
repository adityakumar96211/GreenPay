package com.example.greenpay

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class HistoryActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val mainPrefs = getSharedPreferences("GreenPayPrefs", Context.MODE_PRIVATE)
        val mobile = mainPrefs.getString("LOGGED_IN_USER_MOBILE", null) ?: return

        val userPrefs = getSharedPreferences("GreenPayUser_$mobile", Context.MODE_PRIVATE)
        val historyStr = userPrefs.getString("HISTORY", "") ?: ""
        
        val historyList = mutableListOf<Pair<String, String>>()
        
        if (historyStr.isNotEmpty()) {
            historyStr.split(";").filter { it.isNotEmpty() }.forEach { 
                val parts = it.split(",")
                if (parts.size >= 3) {
                    historyList.add(Pair(parts[0], "${parts[2]}: ${parts[1]}"))
                }
            }
        }

        val listView = findViewById<ListView>(R.id.lvHistory)
        val adapter = CustomHistoryAdapter(this, if (historyList.isEmpty()) listOf(Pair("No transactions", "")) else historyList)
        listView.adapter = adapter
    }

    private class CustomHistoryAdapter(private val context: Context, private val list: List<Pair<String, String>>) : BaseAdapter() {
        override fun getCount(): Int = list.size
        override fun getItem(position: Int) = list[position]
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_custom, parent, false)
            val tvTitle = view.findViewById<TextView>(R.id.tvItemTitle)
            val tvSubtitle = view.findViewById<TextView>(R.id.tvItemSubtitle)
            
            val item = list[position]
            tvTitle.text = item.second
            tvSubtitle.text = item.first
            return view
        }
    }
}