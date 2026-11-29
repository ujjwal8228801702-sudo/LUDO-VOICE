package com.ujjwal.ludovoice

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.RectF
import android.view.View
import android.view.MotionEvent
import kotlin.random.Random

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(LudoBoardView())
    }

    inner class LudoBoardView : View(this) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private val colors = intArrayOf(Color.rgb(229,57,53), Color.rgb(30,136,229), Color.rgb(67,160,71), Color.rgb(253,185,19))
        private val names = arrayOf("RED", "BLUE", "GREEN", "YELLOW")
        private var players = 4
        private var current = 0
        private var dice = 1
        private var hasRolled = false
        private val progress = IntArray(4)
        private var message = "Tap ROLL DICE to start"
        private var rollRect = RectF()

        override fun onDraw(c: Canvas) {
            super.onDraw(c)
            c.drawColor(Color.rgb(12,18,34))
            val w = width.toFloat()
            val cell = (w - 36f) / 15f
            val left = 18f
            val top = 150f
            val board = RectF(left,top,left+cell*15,top+cell*15)
            p.color = Color.WHITE
            p.textAlign = Paint.Align.CENTER
            p.textSize = 27f
            p.typeface = android.graphics.Typeface.create("sans-serif-black",1)
            c.drawText("LUDO VOICE",w/2,55f,p)
            p.textSize = 13f
            p.color = Color.LTGRAY
            c.drawText("${players} PLAYERS  •  LOCAL GAME",w/2,82f,p)
            p.color = Color.rgb(28,39,61)
            c.drawRoundRect(board,18f,18f,p)
            drawHome(c,left,top,cell,0,colors[0])
            drawHome(c,left+cell*10,top,cell,1,colors[1])
            drawHome(c,left,top+cell*10,cell,2,colors[2])
            drawHome(c,left+cell*10,top+cell*10,cell,3,colors[3])
            p.color = Color.WHITE
            c.drawRect(left+cell*6,top+cell*6,left+cell*9,top+cell*9,p)
            val cx = left+cell*7.5f
            val cy = top+cell*7.5f
            val a = android.graphics.Path()
            a.moveTo(cx,top+cell*6); a.lineTo(left+cell*9,cy); a.lineTo(cx,cy); a.close()
            p.color=colors[1]; c.drawPath(a,p)
            val b = android.graphics.Path()
            b.moveTo(cx,top+cell*9); b.lineTo(left+cell*6,cy); b.lineTo(cx,cy); b.close()
            p.color=colors[2]; c.drawPath(b,p)
            val d = android.graphics.Path()
            d.moveTo(left+cell*6,cy); d.lineTo(left+cell*9,top+cell*6); d.lineTo(cx,cy); d.close()
            p.color=colors[0]; c.drawPath(d,p)
            val e = android.graphics.Path()
            e.moveTo(left+cell*9,cy); e.lineTo(left+cell*6,top+cell*9); e.lineTo(cx,cy); e.close()
            p.color=colors[3]; c.drawPath(e,p)
            p.color=Color.WHITE
            p.textSize=16f
            c.drawText("TURN: ${names[current]}",w/2,top+cell*15+42,p)
            p.textSize=42f
            c.drawText("${dice}",w/2,top+cell*15+100,p)
            p.textSize=13f
            p.color=Color.LTGRAY
            c.drawText(message,w/2,top+cell*15+126,p)
            rollRect=RectF(w/2-105,height-105f,w/2+105,height-42f)
            p.color=if(hasRolled) Color.DKGRAY else Color.rgb(106,76,255)
            c.drawRoundRect(rollRect,22f,22f,p)
            p.color=Color.WHITE
            p.textSize=19f
            c.drawText(if(hasRolled) "MOVE TOKEN" else "ROLL DICE",w/2,height-65f,p)
        }

        private fun drawHome(c:Canvas,x:Float,y:Float,cell:Float,index:Int,color:Int) {
            p.color=color
            c.drawRoundRect(RectF(x+4,y+4,x+cell*5-4,y+cell*5-4),18f,18f,p)
            p.color=Color.WHITE
            c.drawRoundRect(RectF(x+cell*.8f,y+cell*.8f,x+cell*4.2f,y+cell*4.2f),12f,12f,p)
            for(i in 0..3) {
                val px=x+cell*(1.65f+(i%2)*1.7f)
                val py=y+cell*(1.65f+(i/2)*1.7f)
                p.color=color; c.drawCircle(px,py,cell*.48f,p)
                p.color=Color.WHITE; c.drawCircle(px,py,cell*.18f,p)
            }
            p.color=Color.BLACK
            p.textSize=10f
            p.textAlign=Paint.Align.CENTER
            c.drawText(names[index],x+cell*2.5f,y+cell*4.65f,p)
        }

        override fun onTouchEvent(event:MotionEvent):Boolean {
            if(event.action==MotionEvent.ACTION_UP && rollRect.contains(event.x,event.y)) {
                if(!hasRolled) {
                    dice=Random.nextInt(1,7)
                    hasRolled=true
                    message=if(dice==6) "Six! Move a token, then roll again." else "Move one token by ${dice} spaces."
                } else {
                    progress[current]+=dice
                    message="${names[current]} moved • ${progress[current]} steps"
                    hasRolled=false
                    current=(current+1)%players
                }
                invalidate()
                return true
            }
            return true
        }
    }
}
