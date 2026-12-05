package com.seca.core.design

import android.graphics.Matrix
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.toPath
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape

/**
 * What shape a face is cut to, where the face is the centrepiece.
 *
 * [Playful] is the default and gives each person a shape of their own, picked from their name
 * so they always keep it. Asked for in #25: somebody wanted one shape for all of them, for a
 * more serious look, and somebody else will want the opposite — so the choice is theirs, with
 * the playful default left as it was.
 */
enum class SecaAvatarShape {
    /** A different shape for each person, picked from their name. */
    Playful,
    Circle,
    Squircle,
    Cookie,
    Clover,
    Sunny,
    Flower,
    ;

    companion object {
        /** The stored name, or [Playful] for anything unwritten or written by a later version. */
        fun of(name: String?): SecaAvatarShape = entries.firstOrNull { it.name == name } ?: Playful
    }
}

/**
 * The shape itself. [seed] only matters for [SecaAvatarShape.Playful], which picks from it so
 * that a person keeps the same shape wherever they appear.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SecaAvatarShape.shapeFor(seed: String): Shape = when (this) {
    SecaAvatarShape.Playful -> when (Math.floorMod(seed.hashCode(), 4)) {
        0 -> MaterialShapes.Cookie9Sided.toShape()
        1 -> MaterialShapes.Clover4Leaf.toShape()
        2 -> MaterialShapes.Sunny.toShape()
        else -> MaterialShapes.Cookie6Sided.toShape()
    }
    SecaAvatarShape.Circle -> CircleShape
    // A squircle is not one of Material's shapes; it is a square rounded until it almost is
    // not one, which is the shape people mean when they ask for it.
    SecaAvatarShape.Squircle -> RoundedCornerShape(percent = SQUIRCLE_PERCENT)
    SecaAvatarShape.Cookie -> MaterialShapes.Cookie9Sided.toShape()
    SecaAvatarShape.Clover -> MaterialShapes.Clover4Leaf.toShape()
    SecaAvatarShape.Sunny -> MaterialShapes.Sunny.toShape()
    SecaAvatarShape.Flower -> MaterialShapes.Flower.toShape()
}

/**
 * The same shape as an Android path, for the places that draw outside Compose: the avatars in
 * the notifications are pixels, and a notification cannot clip a bitmap itself.
 *
 * It repeats the choice [shapeFor] makes rather than sharing it, because one side is a Compose
 * [Shape] and the other a path built from the same Material polygon. The `when` below names
 * every entry, so a shape added to the enum stops the build here rather than drawing as a
 * square in the shade.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun SecaAvatarShape.pathFor(seed: String, side: Float): Path {
    val path = Path()
    val box = RectF(0f, 0f, side, side)
    when (this) {
        SecaAvatarShape.Circle -> path.addOval(box, Path.Direction.CW)
        SecaAvatarShape.Squircle -> {
            val radius = side * SQUIRCLE_PERCENT / 100f
            path.addRoundRect(box, radius, radius, Path.Direction.CW)
        }
        SecaAvatarShape.Playful, SecaAvatarShape.Cookie, SecaAvatarShape.Clover,
        SecaAvatarShape.Sunny, SecaAvatarShape.Flower,
        -> {
            // Where a polygon sits in its own coordinates is the library's business, so the
            // path is measured and then fitted: the face fills the square it is given.
            val drawn = Path()
            polygon(seed).toPath(drawn)
            val bounds = RectF()
            drawn.computeBounds(bounds, true)
            val scale = side / maxOf(bounds.width(), bounds.height(), 1f)
            val matrix = Matrix().apply {
                setScale(scale, scale)
                postTranslate(
                    -bounds.left * scale + (side - bounds.width() * scale) / 2f,
                    -bounds.top * scale + (side - bounds.height() * scale) / 2f,
                )
            }
            drawn.transform(matrix)
            path.set(drawn)
        }
    }
    return path
}

/** The Material polygon this shape is cut from; the two that are not polygons never ask. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun SecaAvatarShape.polygon(seed: String): RoundedPolygon = when (this) {
    SecaAvatarShape.Playful -> when (Math.floorMod(seed.hashCode(), 4)) {
        0 -> MaterialShapes.Cookie9Sided
        1 -> MaterialShapes.Clover4Leaf
        2 -> MaterialShapes.Sunny
        else -> MaterialShapes.Cookie6Sided
    }
    SecaAvatarShape.Clover -> MaterialShapes.Clover4Leaf
    SecaAvatarShape.Sunny -> MaterialShapes.Sunny
    SecaAvatarShape.Flower -> MaterialShapes.Flower
    SecaAvatarShape.Cookie -> MaterialShapes.Cookie9Sided
    // Circle and Squircle are paths of their own; reaching this would be a mistake, and a
    // cookie is a better answer than a crash in a notification.
    SecaAvatarShape.Circle, SecaAvatarShape.Squircle -> MaterialShapes.Cookie9Sided
}

private const val SQUIRCLE_PERCENT = 30
