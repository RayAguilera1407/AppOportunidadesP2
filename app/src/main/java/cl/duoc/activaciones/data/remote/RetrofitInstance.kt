package cl.duoc.activaciones.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    /** 10.0.2.2 es el "localhost" del PC visto desde el emulador. */
    const val URL_XAMPP = "http://10.0.2.2/activaciones_api/"

    val catalogoApi: EventosCatalogoApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_XAMPP)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EventosCatalogoApi::class.java)
    }
}