package com.lastwitness.animation

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** Animation states available to Arash (and, where relevant, to supporting characters). */
enum class Anim { IDLE, WALK, RUN, TURN, EXAMINE, INTERACT, TALK, NOTES, OPEN_DOOR;
    companion object { fun parse(s: String): Anim = when (s) {
        "examine" -> EXAMINE; "interact" -> INTERACT; "talk" -> TALK; "notes" -> NOTES; "door" -> OPEN_DOOR
        else -> EXAMINE } }
}

/** Skeleton pose: foot/hand targets relative to hip/shoulder (in facing space, y down). */
class Pose {
    var bob = 0f; var lean = 0f; var headDip = 0f
    var footFx = 0f; var footFy = 0f; var footBx = 0f; var footBy = 0f
    var handFx = 2f; var handFy = 12f; var handBx = -1f; var handBy = 12f
    var mouth = false
    var item = 0        // 0 none, 1 notebook, 2 magnifier, 3 notebook + pen
    var turn = 0f       // 0..1 front facing amount
    var blink = false
}

object Animator {
    /** Duration of one-shot animations in seconds (looping ones return 0). */
    fun duration(a: Anim): Float = when (a) {
        Anim.TURN -> 0.2f; Anim.INTERACT -> 0.7f; Anim.OPEN_DOOR -> 0.9f; Anim.EXAMINE -> 1.1f; Anim.NOTES -> 1.4f
        else -> 0f
    }

    fun compute(a: Anim, t: Float, phase: Float, p: Pose) {
        p.bob = 0f; p.lean = 0f; p.headDip = 0f
        p.footFx = 0f; p.footFy = 0f; p.footBx = 0f; p.footBy = 0f
        p.handFx = 2f; p.handFy = 12f; p.handBx = -1f; p.handBy = 12f
        p.mouth = false; p.item = 0; p.turn = 0f
        p.blink = (t % 3.4f) > 3.28f
        when (a) {
            Anim.IDLE -> {
                val b = sin(t * 2.1f)
                p.bob = if (b > 0.3f) 1f else 0f
                p.handFy = 12f + b * 0.8f; p.handBy = 12f - b * 0.8f
            }
            Anim.WALK, Anim.RUN -> {
                val run = a == Anim.RUN
                val stride = if (run) 8f else 5.5f
                val lift = if (run) 5f else 3f
                val s = sin(phase); val c = cos(phase)
                p.footFx = s * stride; p.footFy = -max(0f, c) * lift
                p.footBx = -s * stride; p.footBy = -max(0f, -c) * lift
                p.bob = abs(c) * (if (run) 2f else 1f)
                p.lean = if (run) 2.5f else 0.5f
                val sw = if (run) 7f else 4.5f
                p.handFx = -s * sw + (if (run) 3f else 1f); p.handBx = s * sw + (if (run) 3f else 0f)
                p.handFy = if (run) 8f else 12f; p.handBy = p.handFy
            }
            Anim.TURN -> {
                p.turn = sin(min(1f, t / 0.2f) * PI.toFloat())
                p.handFx = 0f; p.handBx = 0f
            }
            Anim.EXAMINE -> {
                p.lean = 2.5f; p.headDip = 2f; p.item = 2
                p.handFx = 9f + sin(t * 3f) * 1.2f; p.handFy = 6f + sin(t * 2f)
                p.footFx = 2f; p.footBx = -2f
            }
            Anim.INTERACT -> {
                val k = sin(min(1f, t / 0.7f) * PI.toFloat())
                p.lean = k * 2f
                p.handFx = 3f + 8f * k; p.handFy = 12f - 4f * k
            }
            Anim.TALK -> {
                val b = sin(t * 2.1f)
                p.bob = if (b > 0.3f) 1f else 0f
                p.mouth = sin(t * 14f) > 0f
                p.handFx = 4f + sin(t * 3.1f) * 3f; p.handFy = 8f - abs(sin(t * 3.1f)) * 3f
                p.handBx = -1f + sin(t * 1.7f); p.handBy = 12f
            }
            Anim.NOTES -> {
                p.headDip = 2f; p.lean = 1.5f; p.item = 3
                p.handBx = 6f; p.handBy = 10f
                p.handFx = 8f + sin(t * 11f) * 1.2f; p.handFy = 10f + sin(t * 7f) * 0.8f
            }
            Anim.OPEN_DOOR -> {
                val k = min(1f, t / 0.45f); val back = max(0f, (t - 0.45f) / 0.45f)
                val reach = k * (1f - back * 0.6f)
                p.lean = reach * 3f
                p.handFx = 3f + 8f * reach; p.handFy = 12f + 2f * reach
                p.footFx = reach * 2f; p.footBx = -reach * 2f
            }
        }
    }
}
