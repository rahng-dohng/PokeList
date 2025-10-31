package com.example.pokemon

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.loopj.android.http.AsyncHttpClient
import com.loopj.android.http.JsonHttpResponseHandler
import cz.msebera.android.httpclient.Header
import org.json.JSONObject
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var ivPokemon: ImageView
    private lateinit var tvName: TextView
    private lateinit var tvType: TextView
    private lateinit var btnFetch: Button
    private val client = AsyncHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ivPokemon = findViewById(R.id.ivPokemon)
        tvName = findViewById(R.id.tvName)
        tvType = findViewById(R.id.tvType)
        btnFetch = findViewById(R.id.btnFetch)

        btnFetch.setOnClickListener { fetchPokemon() }

        // load one immediately when app starts
        fetchPokemon()
    }

    private fun fetchPokemon() {
        val id = Random.nextInt(1, 899)
        val url = "https://pokeapi.co/api/v2/pokemon/$id"

        client.get(url, object : JsonHttpResponseHandler() {

            override fun onSuccess(statusCode: Int, headers: Array<Header>?, response: JSONObject?) {
                if (response == null) return

                val name = response.getString("name").replaceFirstChar { it.uppercase() }

                // get first type name
                val typesArray = response.getJSONArray("types")
                val typeObj = typesArray.getJSONObject(0).getJSONObject("type")
                val type = typeObj.getString("name").replaceFirstChar { it.uppercase() }

                val sprite = response.getJSONObject("sprites")
                    .getJSONObject("other")
                    .getJSONObject("official-artwork")
                    .getString("front_default")

                tvName.text = name
                tvType.text = "Type: $type"

                Glide.with(this@MainActivity)
                    .load(sprite)
                    .into(ivPokemon)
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