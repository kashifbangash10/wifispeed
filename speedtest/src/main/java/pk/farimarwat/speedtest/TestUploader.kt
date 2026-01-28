package pk.farimarwat.speedtest

import android.util.Log
import kotlinx.coroutines.*
import java.io.OutputStream
import java.math.BigDecimal
import java.math.RoundingMode
import java.net.HttpURLConnection
import java.net.URL
import java.security.cert.X509Certificate
import java.util.concurrent.atomic.AtomicLong
import javax.net.ssl.*

class TestUploader constructor(builder:Builder) {
    companion object {
        private val THREADS_COUNT_DEFAULT = 4
        private val THREADS_COUNT_MAX = 10
        private val TIME_OUT_DEFAULT = 15
        var THREAD_SINGLE = 1
        var THREAD_MULTIPLE = 2
    }

    private val mUploadedBytes = AtomicLong(0)
    private var mShouldStop = false
    private var mIsTestRunning = false
    private var mStartTime: Long = 0
    private var mEndTime: Long = 0
    private var mUploadElapsedTime: Double = 0.0
    private var mInstantUploadRate: Double = 0.0
    private var mFinalUploadRate: Double = 0.0
    private var mTimeOut = TIME_OUT_DEFAULT
    private var mListener: TestUploadListener? = null
    private var mUrl:String
    private var mThreadCount = THREADS_COUNT_DEFAULT

    class Builder(val url:String) {
        private var mTimeOut = TIME_OUT_DEFAULT
        private var mListener: TestUploadListener? = null
        private var mThreadCount = THREADS_COUNT_DEFAULT

        fun setTimeOUt(timeout:Int) = apply { this.mTimeOut = timeout }
        fun getTimeout():Int = this.mTimeOut

        fun addListener(listener: TestUploadListener) = apply {
            mListener = listener
        }
        fun getListener(): TestUploadListener? = this.mListener

        fun setThreadsCount(count:Int) = apply {
            when(count){
                THREAD_SINGLE -> mThreadCount = 1
                THREAD_MULTIPLE -> mThreadCount = THREADS_COUNT_DEFAULT
                else -> mThreadCount = THREADS_COUNT_MAX
            }
        }
        fun getThreadsCount() = mThreadCount
        fun build():TestUploader = TestUploader(this)
    }
    init {
        this.mTimeOut = builder.getTimeout()
        this.mListener = builder.getListener()
        this.mUrl = builder.url
        this.mThreadCount = builder.getThreadsCount()
    }
    fun start() {
        mShouldStop = false
        val exp = CoroutineExceptionHandler { _, throwable ->
            stop()
            throwable.message?.let {
                mListener?.onError(it)
            }
        }
        CoroutineScope(Dispatchers.IO + exp).launch {
            mUploadedBytes.set(0)
            mStartTime = System.currentTimeMillis()
            mListener?.onStart()
            mIsTestRunning = true
            
            for (i in 1..mThreadCount) {
                task()
            }
            
            while(true){
                delay(300)
                mEndTime = System.currentTimeMillis()
                mUploadElapsedTime = ((mEndTime - mStartTime) / 1000.0)
                
                val currentBytes = mUploadedBytes.get()
                mInstantUploadRate = roundNow(((currentBytes * 8.0) / (1000 * 1000.0)) / mUploadElapsedTime, 2)
                
                mListener?.onProgress(mInstantUploadRate, mUploadElapsedTime)
                
                if(mShouldStop || mUploadElapsedTime >= mTimeOut){
                    break
                }
            }
            mEndTime = System.currentTimeMillis()
            mUploadElapsedTime = ((mEndTime - mStartTime) / 1000.0)
            mFinalUploadRate = roundNow(((mUploadedBytes.get() * 8.0) / (1000 * 1000.0)) / mUploadElapsedTime, 2)
            
            mListener?.onFinished(mFinalUploadRate,
                (mUploadedBytes.get() / 1000).toInt(),
                mUploadElapsedTime)
            mIsTestRunning = false
        }
    }
    fun task() {
        val exp = CoroutineExceptionHandler { _, throwable ->
            Log.e("TestUploader", "Thread Error: ${throwable.message}")
        }
        CoroutineScope(Dispatchers.IO + exp).launch {
            val buffer = ByteArray(256 * 1024) // 256KB buffer
            
            val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                override fun getAcceptedIssuers(): Array<X509Certificate>? = null
                override fun checkClientTrusted(certs: Array<X509Certificate>, authType: String) {}
                override fun checkServerTrusted(certs: Array<X509Certificate>, authType: String) {}
            })

            val sc = SSLContext.getInstance("SSL")
            sc.init(null, trustAllCerts, java.security.SecureRandom())

            while (!mShouldStop) {
                var mHttpConn: HttpURLConnection? = null
                var outputStream: OutputStream? = null
                try {
                    val url = URL(getUrl())
                    mHttpConn = url.openConnection() as HttpURLConnection
                    if (mHttpConn is HttpsURLConnection) {
                        mHttpConn.sslSocketFactory = sc.socketFactory
                        mHttpConn.hostnameVerifier = HostnameVerifier { _, _ -> true }
                    }
                    mHttpConn.doOutput = true
                    mHttpConn.requestMethod = "POST"
                    mHttpConn.setRequestProperty("Connection", "Keep-Alive")
                    mHttpConn.connectTimeout = 5000
                    mHttpConn.readTimeout = 5000
                    mHttpConn.connect()
                    
                    outputStream = mHttpConn.outputStream
                    outputStream.write(buffer)
                    outputStream.flush()
                    
                    if(mHttpConn.responseCode == HttpURLConnection.HTTP_OK){
                        mUploadedBytes.addAndGet(buffer.size.toLong())
                    }
                } catch (e: Exception) {
                    Log.e("TestUploader", "Upload error: ${e.message}")
                    delay(500) // Wait before retrying
                } finally {
                    outputStream?.close()
                    mHttpConn?.disconnect()
                }
                
                val currentElapsed = (System.currentTimeMillis() - mStartTime) / 1000.0
                if (currentElapsed > mTimeOut || mShouldStop) break
            }
        }
    }
    private fun getUrl():String = this.mUrl
    private fun getInstantUploadRate(): Double = mInstantUploadRate

    private fun roundNow(value: Double, places: Int): Double {
        if (value.isInfinite() || value.isNaN()) return 0.0
        return BigDecimal(value).setScale(places, RoundingMode.HALF_UP).toDouble()
    }

    fun addListener(listener: TestUploadListener) {
        mListener = listener
    }

    fun removeListener() {
        mListener = null
    }

    fun stop() {
        mShouldStop = true
    }

    interface TestUploadListener {
        fun onStart()
        fun onProgress(progress: Double, elapsedTimeMillis: Double)
        fun onFinished(finalprogress: Double, datausedinkb: Int, elapsedTimeMillis: Double)
        fun onError(msg: String)
    }
}
