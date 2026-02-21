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

class LeaderboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboard)

        val mainPrefs = getSharedPreferences("GreenPayPrefs", Context.MODE_PRIVATE)
        val allUsersStr = mainPrefs.getString("ALL_USERS", "") ?: ""
        
        val usersData = mutableListOf<Pair<String, Int>>()
        
        if (allUsersStr.isNotEmpty()) {
            val mobiles = allUsersStr.split(",")
            for (mobile in mobiles) {
                val userPrefs = getSharedPreferences("GreenPayUser_$mobile", Context.MODE_PRIVATE)
                val name = userPrefs.getString("USER_NAME", "User") ?: "User"
                val points = userPrefs.getInt("TOTAL_POINTS", 0)
                usersData.add(Pair(name, points))
            }
        }

        val sortedUsers = usersData.sortedByDescending { it.second }
        val displayList = sortedUsers.mapIndexed { index, pair ->
            Pair("#${index + 1} ${pair.first}", "${pair.second} Points")
        }

        val listView = findViewById<ListView>(R.id.lvLeaderboard)
        val adapter = CustomLeaderboardAdapter(this, if (displayList.isEmpty()) listOf(Pair("No users yet", "")) else displayList)
        listView.adapter = adapter
    }

    private class CustomLeaderboardAdapter(private val context: Context, private val list: List<Pair<String, String>>) : BaseAdapter() {
        override fun getCount(): Int = list.size
        override fun getItem(position: Int) = list[position]
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_custom, parent, false)
            val tvTitle = view.findViewById<TextView>(R.id.tvItemTitle)
            val tvSubtitle = view.findViewById<TextView>(R.id.tvItemSubtitle)
            
            val item = list[position]
            tvTitle.text = item.first
            tvSubtitle.text = item.second
            return view
        }
    }
}