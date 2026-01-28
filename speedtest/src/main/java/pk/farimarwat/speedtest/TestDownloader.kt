package pk.farimarwat.speedtest

import android.annotation.SuppressLint
import android.util.Log
import kotlinx.coroutines.*
import java.io.InputStream
import java.math.BigDecimal
import java.math.RoundingMode
import java.net.HttpURLConnection
import java.net.URL
import java.security.cert.X509Certificate
import java.util.concurrent.atomic.AtomicLong
import javax.net.ssl.*

class TestDownloader private constructor(builder:Builder){
    companion object {
        private val THREADS_COUNT_DEFAULT = 4
        private val TIME_OUT_DEFAULT = 10
        var THREAD_SINGLE = 1
        var THREAD_MULTIPLE = 2
    }

    private val mDownloadedByte = AtomicLong(0)
    private var mShouldStop = false
    private var mIsTestRunning = false
    private var mStartTime: Long = 0
    private var mEndTime: Long = 0
    private var mDownloadElapsedTime: Double = 0.0
    private var mFinalDownloadRate: Double = 0.0
    private var mInstantDownloadRate: Double = 0.0
    private var mTimeout = TIME_OUT_DEFAULT
    private  var mUrl:String
    private var mListener: TestDownloadListener? = null
    private var mThreadCount = THREADS_COUNT_DEFAULT

    class Builder(val url:String) {
        private var mTimeOut = TIME_OUT_DEFAULT
        private var mListener:TestDownloadListener? = null
        private var mThreadCount = THREADS_COUNT_DEFAULT

        fun setTimeOUt(timeout:Int) = apply { this.mTimeOut = timeout }
        fun getTimeout():Int = this.mTimeOut

        fun addListener(listener: TestDownloadListener) = apply {
            mListener = listener
        }
        fun getListener():TestDownloadListener? = this.mListener

        fun setThreadsCount(count:Int) = apply {
            when(count){
                THREAD_SINGLE -> mThreadCount = 1
                THREAD_MULTIPLE -> mThreadCount = THREADS_COUNT_DEFAULT
                else -> mThreadCount =  THREADS_COUNT_DEFAULT
            }
        }
        fun getThreadsCount() = mThreadCount
        fun build():TestDownloader = TestDownloader(this)
    }
    init {
        this.mTimeout = builder.getTimeout()
        this.mListener = builder.getListener()
        this.mUrl = builder.url
        this.mThreadCount = builder.getThreadsCount()
    }
    fun start() {
        mShouldStop = false
       if(!mIsTestRunning){
           val exp = CoroutineExceptionHandler { _, throwable ->
               stop()
               throwable.message?.let {
                   mListener?.onError(it)
               }
           }
           CoroutineScope(Dispatchers.IO + exp).launch {
               mListener?.onStart()
               mDownloadedByte.set(0)
               mDownloadElapsedTime = 0.0
               mIsTestRunning = true
               mStartTime = System.currentTimeMillis()
               
               for (i in 1..mThreadCount) {
                   task()
               }
               
               while(true){
                   delay(300)
                   mEndTime = System.currentTimeMillis()
                   mDownloadElapsedTime = ((mEndTime - mStartTime) / 1000.0)
                   
                   val currentBytes = mDownloadedByte.get()
                   mInstantDownloadRate = roundNow(((currentBytes * 8.0) / (1000 * 1000.0)) / mDownloadElapsedTime, 2)
                   
                   mListener?.onProgress(mInstantDownloadRate, mDownloadElapsedTime)
                   
                   if(mDownloadElapsedTime >= mTimeout || mShouldStop){
                       break
                   }
               }

               mEndTime = System.currentTimeMillis()
               mDownloadElapsedTime = ((mEndTime - mStartTime) / 1000.0)
               mFinalDownloadRate = roundNow(((mDownloadedByte.get() * 8.0) / (1000 * 1000.0)) / mDownloadElapsedTime, 2)
               
               mListener?.onFinished(mFinalDownloadRate,
                   (mDownloadedByte.get() / 1000).toInt(),
                   mDownloadElapsedTime)
               mIsTestRunning = false

           }
       }
    }

    private fun task() {
        val exp = CoroutineExceptionHandler { _, throwable ->
            Log.e("TestDownloader", "Thread Error: ${throwable.message}")
        }
        CoroutineScope(Dispatchers.IO + exp).launch {
            val fileUrls = listOf(
                "${getUrl()}random4000x4000.jpg",
                "${getUrl()}random3000x3000.jpg",
                "${getUrl()}random2000x2000.jpg",
                "${getUrl()}random1000x1000.jpg"
            )
            
            val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                override fun getAcceptedIssuers(): Array<X509Certificate>? = null
                override fun checkClientTrusted(certs: Array<X509Certificate>, authType: String) {}
                override fun checkServerTrusted(certs: Array<X509Certificate>, authType: String) {}
            })

            val sc = SSLContext.getInstance("SSL")
            sc.init(null, trustAllCerts, java.security.SecureRandom())
            
            outerloop@ for (link in fileUrls) {
                if (mShouldStop) break
                
                var mHttpConn: HttpURLConnection? = null
                var mInputStream: InputStream? = null
                try {
                    val mUrl = URL(link)
                    mHttpConn = mUrl.openConnection() as HttpURLConnection
                    if (mHttpConn is HttpsURLConnection) {
                        mHttpConn.sslSocketFactory = sc.socketFactory
                        mHttpConn.hostnameVerifier = HostnameVerifier { _, _ -> true }
                    }
                    mHttpConn.connectTimeout = 5000
                    mHttpConn.readTimeout = 5000
                    mHttpConn.connect()
                    
                    if (mHttpConn.responseCode == HttpURLConnection.HTTP_OK) {
                        val buffer = ByteArray(64 * 1024)
                        mInputStream = mHttpConn.inputStream
                        while (true) {
                            val len = mInputStream.read(buffer)
                            if (len == -1) break
                            
                            mDownloadedByte.addAndGet(len.toLong())
                            
                            if (mDownloadElapsedTime > mTimeout || mShouldStop) {
                                break@outerloop
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("TestDownloader", "Link Error: ${e.message}")
                } finally {
                    mInputStream?.close()
                    mHttpConn?.disconnect()
                }
            }
        }
    }

    private fun getInstantDownloadRate(): Double = mInstantDownloadRate
    private fun getUrl():String = this.mUrl

    fun removeListener() {
        mListener = null
    }

    fun stop() {
        mShouldStop = true
    }

    private fun roundNow(value: Double, places: Int): Double {
        if (value.isInfinite() || value.isNaN()) return 0.0
        return BigDecimal(value).setScale(places, RoundingMode.HALF_UP).toDouble()
    }

    interface TestDownloadListener {
        fun onStart()
        fun onProgress(progress: Double, elapsedTimeMillis: Double)
        fun onFinished(finalprogress: Double, datausedinkb: Int, elapsedTimeMillis: Double)
        fun onError(msg: String)
    }
}
