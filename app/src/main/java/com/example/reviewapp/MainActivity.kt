package com.example.reviewapp

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.content.MediaType.Companion.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import coil.compose.ImagePainter
import coil.compose.rememberImagePainter
import com.example.reviewapp.ui.theme.ReviewAppTheme
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    val contentProvider: ContentProvider = ContentProvider()
    var curPage = 0
    val PAGE_SIZE = 20
    var items: List<ContentProvider.PokedexListEntry> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ReviewAppTheme {
                PokemonListScreen()
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun PokemonListScreen() {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize()
        ) {
            var isLoading by remember { mutableStateOf(true) }
            LaunchedEffect(Unit) {
                isLoading = true

                try {
                    val result = contentProvider.getPokemonList(PAGE_SIZE, curPage * PAGE_SIZE)
                    if (result.data != null) {
                        items = result.data
                    }
                    isLoading = false
                } catch (e: Exception) {
                    isLoading = false
                }

            }
            if (!isLoading) {
                Column {
                    Spacer(modifier = Modifier.height(20.dp))
                    Image(
                        painter = painterResource(
                            id = R.drawable.ic_launcher_foreground
                        ),
                        contentDescription = "Pokemon",
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(CenterHorizontally)
                    )
                    SearchBar(
                        hint = "Search...",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
//                viewModel.searchPokemonList(it)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    PokemonList()
                }
            }
        }
    }

    @Composable
    fun PokemonList() {
        LazyColumn(contentPadding = PaddingValues(16.dp)) {
            items(items.size) {
                PokedexRow(rowIndex = it, entries = items)
            }
        }
    }

    @Composable
    fun PokedexRow(
        rowIndex: Int,
        entries: List<ContentProvider.PokedexListEntry>,
    ) {
        Column {
            Row {
                PokedexEntry(
                    entry = entries[rowIndex * 2],
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(16.dp))
                if (entries.size >= rowIndex * 2 + 2) {
                    PokedexEntry(
                        entry = entries[rowIndex * 2 + 1],
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    @OptIn(ExperimentalCoilApi::class)
    @Composable
    fun PokedexEntry(
        entry: ContentProvider.PokedexListEntry,
        modifier: Modifier = Modifier,
    ) {
        val defaultDominantColor = MaterialTheme.colorScheme.surface
        var dominantColor by remember {
            mutableStateOf(defaultDominantColor)
        }
        Box(
            modifier = modifier
                .shadow(5.dp, RoundedCornerShape(10.dp))
                .clip(RoundedCornerShape(10.dp))
                .aspectRatio(1f)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            dominantColor,
                            defaultDominantColor
                        )
                    )
                ),
            contentAlignment = Center
        ) {
            val painter = rememberImagePainter(
                data = entry.imgUrl
            )
            Box {
                val painterState = painter.state
                Image(
                    painter = painter,
                    contentDescription = entry.name,
                    modifier = Modifier
                        .size(120.dp)
                )
                when (painterState) {
                    is ImagePainter.State.Loading -> {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .scale(0.5f)
                        )
                    }

                    is ImagePainter.State.Success -> {
                        LaunchedEffect(key1 = Unit) {
                            launch {
                                val image = painter.imageLoader.execute(painter.request).drawable
                                calcDominantColor(image!!) {
                                    dominantColor = it
                                }
                            }
                        }
                    }

                    else -> {
                        Log.d("Banana", "painterState $painterState")
                    }
                }
                Text(
                    text = entry.name,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    @Composable
    fun SearchBar(
        modifier: Modifier = Modifier,
        hint: String = "",
        onSearch: (String) -> Unit = {}
    ) {
        var text by remember {
            mutableStateOf("")
        }
        var isHintDisplayed by remember {
            mutableStateOf(hint != "")
        }

        Box(modifier = modifier) {
            BasicTextField(
                value = text,
                onValueChange = {
                    text = it
                    onSearch(it)
                },
                maxLines = 1,
                singleLine = true,
                textStyle = TextStyle(color = Color.Black),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(5.dp, CircleShape)
                    .background(Color.White, CircleShape)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .onFocusChanged {
                        isHintDisplayed = !it.isFocused && text.isNotEmpty()
                    }
            )
            if (isHintDisplayed) {
                Text(
                    text = hint,
                    color = Color.LightGray,
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }
        }
    }

    fun calcDominantColor(drawable: Drawable, onFinish: (Color) -> Unit) {
        val bmp = (drawable as BitmapDrawable).bitmap.copy(Bitmap.Config.ARGB_8888, true)

        Palette.from(bmp).generate { palette ->
            palette?.dominantSwatch?.rgb?.let { colorValue ->
                onFinish(Color(colorValue))
            }
        }
    }
}