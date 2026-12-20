package app.rickandmorty.data.graphql

import com.apollographql.apollo.exception.ApolloHttpException
import com.apollographql.apollo.exception.ApolloNetworkException
import com.apollographql.apollo.exception.ApolloOfflineException
import com.apollographql.apollo.interceptor.RetryContext
import com.apollographql.apollo.interceptor.RetryStrategy
import kotlin.math.pow
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay

private const val DEFAULT_MAX_RETRIES = 2
private const val HTTP_TOO_MANY_REQUESTS = 429
private const val JITTER_FACTOR = 0.25
private val MIN_RETRY_DELAY = 100.milliseconds
private val MAX_RETRY_DELAY = 10.seconds

internal class RamRetryStrategy(
  private val maxRetries: Int = DEFAULT_MAX_RETRIES,
  private val random: Random = Random.Default,
) : RetryStrategy {
  override suspend fun shouldRetry(context: RetryContext): Boolean {
    if (context.request.retryOnError != true || context.attempt >= maxRetries) {
      return false
    }
    if (context.networkMonitor?.isOnline?.value == false) {
      return false
    }

    val exception = context.response.exception ?: return false
    val retryAfterDelay =
      when (exception) {
        is ApolloOfflineException -> return false
        is ApolloNetworkException -> null
        is ApolloHttpException ->
          if (exception.statusCode in 500..599 || exception.statusCode == HTTP_TOO_MANY_REQUESTS) {
            exception.headers
              .firstOrNull { it.name.equals("Retry-After", ignoreCase = true) }
              ?.value
              ?.trim()
              ?.toLongOrNull()
              ?.seconds
          } else {
            return false
          }
        else -> return false
      }

    val delayDuration =
      retryAfterDelay?.coerceIn(MIN_RETRY_DELAY, MAX_RETRY_DELAY)
        ?: exponentialBackoffWithJitter(context.attempt)
    delay(delayDuration)
    return true
  }

  private fun exponentialBackoffWithJitter(attempt: Int): Duration {
    val baseMillis = 2.0.pow(attempt) * 1_000.0
    val jitterMultiplier = 1.0 + random.nextDouble(from = -JITTER_FACTOR, until = JITTER_FACTOR)
    return (baseMillis * jitterMultiplier)
      .toLong()
      .milliseconds
      .coerceIn(MIN_RETRY_DELAY, MAX_RETRY_DELAY)
  }
}
