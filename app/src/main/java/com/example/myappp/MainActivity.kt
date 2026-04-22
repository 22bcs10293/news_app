package com.example.myappp

import android.content.Intent
import android.os.Bundle
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import org.xml.sax.Attributes
import org.xml.sax.helpers.DefaultHandler
import javax.xml.parsers.SAXParserFactory

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        fetchNews()
    }

    private fun fetchNews() {

        val url = "https://news.google.com/rss?hl=en-IN&gl=IN&ceid=IN:en"

        Thread {
            try {
                val stream = java.net.URL(url).openStream()
                val parser = SAXParserFactory.newInstance().newSAXParser()

                val handler = object : DefaultHandler() {

                    val list = mutableListOf<Article>()
                    var currentTitle = ""
                    var currentDesc = ""
                    var currentTag = ""

                    override fun startElement(uri: String?, localName: String?, qName: String?, attributes: Attributes?) {
                        currentTag = qName ?: ""
                    }

                    override fun characters(ch: CharArray?, start: Int, length: Int) {
                        val value = String(ch!!, start, length)

                        if (currentTag.equals("title", true)) currentTitle += value
                        if (currentTag.equals("description", true)) currentDesc += value
                    }

                    override fun endElement(uri: String?, localName: String?, qName: String?) {
                        if (qName.equals("item", true)) {

                            val imageUrl = extractImageUrl(currentDesc)
                            val cleanDesc = Html.fromHtml(currentDesc).toString()

                            list.add(
                                Article(
                                    currentTitle.trim(),
                                    cleanDesc.trim(),
                                    imageUrl
                                )
                            )

                            currentTitle = ""
                            currentDesc = ""
                        }
                    }

                    override fun endDocument() {
                        runOnUiThread {
                            recyclerView.adapter = NewsAdapter(list)
                        }
                    }
                }

                parser.parse(stream, handler)

            } catch (e: Exception) {
                runOnUiThread { showDummyData() }
            }
        }.start()
    }

    private fun extractImageUrl(desc: String): String {
        val regex = Regex("src=\"(https://[^\"]+)\"")
        return regex.find(desc)?.groups?.get(1)?.value ?: ""
    }

    private fun showDummyData() {
        val dummyList = listOf(
            Article("India Tech 🚀", "AI is growing fast", ""),
            Article("Android Dev 📱", "Kotlin + XML used", ""),
            Article("Breaking News 📰", "Demo working", "")
        )
        recyclerView.adapter = NewsAdapter(dummyList)
    }

    data class Article(
        val title: String,
        val description: String,
        val imageUrl: String
    )

    class NewsAdapter(private val list: List<Article>) :
        RecyclerView.Adapter<NewsAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val image: ImageView = view.findViewById(R.id.image)
            val title: TextView = view.findViewById(R.id.title)
            val desc: TextView = view.findViewById(R.id.desc)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_news, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {

            val article = list[position]

            holder.title.text = article.title
            holder.desc.text = article.description

            val imageUrl = if (article.imageUrl.isNotEmpty()) {
                article.imageUrl
            } else {
                "https://picsum.photos/400/200?random=$position"
            }

            Picasso.get().load(imageUrl).into(holder.image)

            holder.itemView.setOnClickListener {
                val context = holder.itemView.context
                val intent = Intent(context, DetailActivity::class.java)

                intent.putExtra("title", article.title)
                intent.putExtra("desc", article.description)
                intent.putExtra("image", imageUrl)

                context.startActivity(intent)
            }
        }

        override fun getItemCount(): Int = list.size
    }
}