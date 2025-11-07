package com.example.pokemon

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.loopj.android.http.AsyncHttpClient
import com.loopj.android.http.JsonHttpResponseHandler
import cz.msebera.android.httpclient.Header
import org.json.JSONObject
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private val client = AsyncHttpClient()
    private lateinit var rv: RecyclerView
    private lateinit var btnFetch: Button
    private val data = mutableListOf<Pokemon>()
    private lateinit var adapter: PokemonAdapter
    private var page = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rv = findViewById(R.id.rvList)
        btnFetch = findViewById(R.id.btnFetch)

        adapter = PokemonAdapter(data)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        btnFetch.setOnClickListener {
            page = (page + 1) % 18
            val offset = page * 50
            Toast.makeText(this, "Reloading… page=$page", Toast.LENGTH_SHORT).show()
            fetchList(offset = offset)
        }

        fetchList()
    }

    private fun fetchList(limit: Int = 50, offset: Int = 0) {
        val url = "https://pokeapi.co/api/v2/pokemon?limit=$limit&offset=$offset"

        client.get(url, object : JsonHttpResponseHandler() {
            override fun onSuccess(statusCode: Int, headers: Array<Header>?, response: JSONObject?) {
                if (response == null) return

                val results = response.getJSONArray("results")
                data.clear()

                for (i in 0 until results.length()) {
                    val obj = results.getJSONObject(i)
                    val name = obj.getString("name")
                    val detailUrl = obj.getString("url") // ends with .../pokemon/25/

                    val id = detailUrl.trimEnd('/').split("/").last().toInt()
                    val imageUrl =
                        "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"

                    data.add(Pokemon(id = id, name = name, imageUrl = imageUrl))
                }

                adapter.notifyDataSetChanged()
            }

            override fun onFailure(
                statusCode: Int,
                headers: Array<Header>?,
                throwable: Throwable?,
                errorResponse: JSONObject?
            ) {
                Toast.makeText(this@MainActivity, "Request failed ($statusCode)", Toast.LENGTH_SHORT).show()
            }
        })
    }
}