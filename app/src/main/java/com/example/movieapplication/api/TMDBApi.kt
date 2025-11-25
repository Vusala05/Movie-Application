import com.example.movieapplication.model.GenreResponse
import com.example.movieapplication.model.MovieDetailsResponse
import com.example.movieapplication.model.MovieResponse
import com.example.movieapplication.util.Constants
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TMDBApi {

    @GET("movie/popular")
   suspend fun getPopularMovies(
        @Query("api_key")
        apiKey: String = Constants.API_KEY,
        @Query("language")
        language: String = "en-US",
        @Query("page")
        page: Int = 1
    ): Response<MovieResponse>

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(
        @Query("api_key")
        apiKey: String = Constants.API_KEY,
        @Query("language")
        language: String = "en-US",
        @Query("page")
        page: Int = 1
    ): Response<MovieResponse>

    @GET("movie/upcoming")
   suspend fun getUpcomingMovies(
        @Query("api_key")
        apiKey: String = Constants.API_KEY,
        @Query("language")
        language: String = "en-US",
        @Query("page")
        page: Int = 1
    ): Response<MovieResponse>

    @GET("movie/{movie_id}")
   suspend fun getMovieDetails(
        @Path("movie_id")
        movieId: Int,
        @Query("api_key")
        apiKey: String = Constants.API_KEY,
        @Query("append_to_response")
        append: String = "videos,images,credits"
    ): Response<MovieDetailsResponse>

    @GET("search/movie")
   suspend fun searchMovies(
        @Query("api_key")
        apiKey: String = Constants.API_KEY,
        @Query("query")
        query: String,
        @Query("language")
        language: String = "en-US",
        @Query("page")
        page: Int = 1,
        @Query("include_adult")
        includeAdult: Boolean = false
    ): Response<MovieResponse>

    @GET("genre/movie/list")
   suspend fun getGenres(
        @Query("api_key")
        apiKey: String = Constants.API_KEY,
        @Query("language")
        language: String = "en-US"
    ): Response<GenreResponse>

    @GET("discover/movie")
   suspend fun getMoviesByGenre(
        @Query("api_key")
        apiKey: String = Constants.API_KEY,
        @Query("with_genres")
        genreId: Int,
        @Query("language")
        language: String = "en-US",
        @Query("sort_by")
        sortBy: String = "popularity.desc",
        @Query("page")
        page: Int = 1
    ): Response<MovieResponse>
}
