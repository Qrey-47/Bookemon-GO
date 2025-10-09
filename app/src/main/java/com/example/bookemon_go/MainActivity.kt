package com.example.bookemon_go

import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.google.ar.sceneform.AnchorNode
import com.google.ar.sceneform.rendering.ModelRenderable
import com.google.ar.sceneform.ux.ArFragment
import com.google.ar.sceneform.ux.TransformableNode
import android.widget.TextView
import com.google.ar.core.HitResult
import com.google.ar.core.Plane

class MainActivity : AppCompatActivity() {
    private lateinit var arFragment: ArFragment
    private lateinit var scoreText: TextView
    private var score = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        arFragment = supportFragmentManager.findFragmentById(R.id.arFragment) as ArFragment
        scoreText = findViewById(R.id.scoreText)

        arFragment.setOnTapArPlaneListener { hitResult: HitResult, plane: Plane, motionEvent ->
            addCreature(hitResult)
        }
    }

    private fun addCreature(hitResult: HitResult) {
        val anchor = hitResult.createAnchor()

        ModelRenderable.builder()
            .setSource(this, Uri.parse("models/book.glb"))
            .build()
            .thenAccept { modelRenderable ->
                val anchorNode = AnchorNode(anchor)
                anchorNode.setParent(arFragment.arSceneView.scene)

                val creature = TransformableNode(arFragment.transformationSystem)
                creature.setParent(anchorNode)
                creature.renderable = modelRenderable

                creature.setOnTapListener { _, _ ->
                    score++
                    scoreText.text = "Score: $score"
                    anchorNode.setParent(null) // removes creature
                }
            }
            .exceptionally {
                it.printStackTrace()
                null
            }
    }
}
