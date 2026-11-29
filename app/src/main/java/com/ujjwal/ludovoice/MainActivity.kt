package com.ujjwal.ludovoice

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.view.View
import android.view.MotionEvent
import kotlin.random.Random

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(LudoView())
    }

    inner class LudoView : View(this) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private val bg = Color.rgb(11,17,32)
        private val panel = Color.rgb(27,38,61)
        private val purple = Color.rgb(111,82,255)
        private val colors = intArrayOf(Color.rgb(235,65,77),Color.rgb(45,135,239),Color.rgb(39,181,117),Color.rgb(248,183,47))
        private val names = arrayOf("RED","BLUE","GREEN","YELLOW")
        private var page = "home"
        private var players = 4
        private var turn = 0
        private var dice = 1
        private var rolled = false
        private val buttons = mutableMapOf<String,RectF>()
        private val track = arrayOf(
            intArrayOf(1,6),intArrayOf(2,6),intArrayOf(3,6),intArrayOf(4,6),intArrayOf(5,6),intArrayOf(6,5),intArrayOf(6,4),intArrayOf(6,3),intArrayOf(6,2),intArrayOf(6,1),intArrayOf(6,0),intArrayOf(7,0),intArrayOf(8,0),intArrayOf(8,1),intArrayOf(8,2),intArrayOf(8,3),intArrayOf(8,4),intArrayOf(8,5),intArrayOf(9,6),intArrayOf(10,6),intArrayOf(11,6),intArrayOf(12,6),intArrayOf(13,6),intArrayOf(14,6),intArrayOf(14,7),intArrayOf(14,8),intArrayOf(13,8),intArrayOf(12,8),intArrayOf(11,8),intArrayOf(10,8),intArrayOf(9,8),intArrayOf(8,9),intArrayOf(8,10),intArrayOf(8,11),intArrayOf(8,12),intArrayOf(8,13),intArrayOf(8,14),intArrayOf(7,14),intArrayOf(6,14),intArrayOf(6,13),intArrayOf(6,12),intArrayOf(6,11),intArrayOf(6,10),intArrayOf(6,9),intArrayOf(5,8),intArrayOf(4,8),intArrayOf(3,8),intArrayOf(2,8),intArrayOf(1,8),intArrayOf(0,8),intArrayOf(0,7),intArrayOf(0,6)
        )
        private fun label(c:Canvas,s:String,x:Float,y:Float,size:Float,color:Int=Color.WHITE,bold:Boolean=false) {
            p.color=color; p.textSize=size; p.textAlign=Paint.Align.CENTER
            p.typeface=Typeface.create("sans-serif",if(bold) Typeface.BOLD else Typeface.NORMAL); c.drawText(s,x,y,p)
        }
        private fun button(c:Canvas,id:String,s:String,x:Float,y:Float,w:Float,h:Float,fill:Int=panel) {
            val r=RectF(x,y,x+w,y+h); buttons[id]=r; p.color=fill; c.drawRoundRect(r,18f,18f,p)
            p.color=Color.argb(45,255,255,255); p.style=Paint.Style.STROKE; c.drawRoundRect(r,18f,18f,p); p.style=Paint.Style.FILL
            label(c,s,x+w/2,y+h/2+6,15f,Color.WHITE,true)
        }
        override fun onDraw(c:Canvas) {
            super.onDraw(c); c.drawColor(bg); buttons.clear()
            if(page=="board") drawBoard(c) else drawMenu(c)
        }
        private fun drawMenu(c:Canvas) {
            val w=width.toFloat()
            label(c,"LUDO VOICE",w/2,55f,28f,Color.WHITE,true)
            label(c,if(page=="home") "PLAY YOUR WAY" else page.uppercase(),w/2,103f,20f,Color.rgb(183,170,255),true)
            label(c,if(page=="home") "Classic Ludo • Friends • Voice rooms" else "Choose an option",w/2,129f,12f,Color.LTGRAY)
            var y=170f
            if(page=="home") {
                button(c,"quick","▶   PLAY LOCAL GAME",24f,y,w-48,62f,purple); y+=76
                button(c,"online","🌐   PLAY ONLINE",24f,y,w-48,58f); y+=70
                button(c,"friends","♟   FRIENDS & INVITES",24f,y,w-48,58f); y+=70
                button(c,"voice","🎙   VOICE CHAT",24f,y,w-48,58f); y+=82
                label(c,"SELECT PLAYERS",w/2,y,12f,Color.LTGRAY,true); y+=18
                val bw=(w-64)/3
                for(n in 2..4) button(c,"p"+n,n.toString()+" PLAYERS",24+(n-2)*(bw+8),y,bw,50f,if(players==n) purple else panel)
            } else {
                val options=when(page) {
                    "online" -> listOf("CREATE ROOM","JOIN ROOM","ROOM CODE INVITE")
                    "friends" -> listOf("ADD FRIEND","SEARCH BY EMAIL","INVITE FRIEND")
                    else -> listOf("MICROPHONE  •  OFF","SPEAKER  •  ON","VOICE ROOM")
                }
                for((i,s) in options.withIndex()) { button(c,"opt"+i,s,24f,y,w-48,58f,if(i==0) purple else panel); y+=72 }
                label(c,when(page) {
                    "online" -> "Online rooms need multiplayer server setup"
                    "friends" -> "Friend search and Gmail invites need account setup"
                    else -> "Live voice needs room connection and secure voice token"
                },w/2,height-80f,11f,Color.LTGRAY)
                button(c,"back","←   BACK",24f,height-62f,120f,44f)
            }
            if(page=="home") label(c,"Roll the dice • Race home • Win together",w/2,height-28f,11f,Color.LTGRAY)
        }
        private fun home(c:Canvas,x:Float,y:Float,cell:Float,index:Int) {
            p.color=colors[index]; c.drawRect(x,y,x+5*cell,y+5*cell,p)
            p.color=Color.WHITE; c.drawRoundRect(RectF(x+.65f*cell,y+.65f*cell,x+4.35f*cell,y+4.35f*cell),10f,10f,p)
            p.color=Color.rgb(225,230,240); c.drawRoundRect(RectF(x+1.25f*cell,y+1.25f*cell,x+3.75f*cell,y+3.75f*cell),8f,8f,p)
            for(i in 0..3) { val tx=x+cell*(1.65f+(i%2)*1.7f); val ty=y+cell*(1.65f+(i/2)*1.7f); p.color=colors[index]; c.drawCircle(tx,ty,cell*.38f,p); p.color=Color.WHITE; c.drawCircle(tx,ty,cell*.16f,p) }
        }
        private fun drawBoard(c:Canvas) {
            val w=width.toFloat(); label(c,"LUDO VOICE",w/2,38f,23f,Color.WHITE,true)
            label(c,"TURN: "+names[turn],w/2,69f,13f,colors[turn],true)
            val cell=(w-28)/15; val l=14f; val t=91f
            p.color=Color.WHITE; c.drawRoundRect(RectF(l,t,l+15*cell,t+15*cell),10f,10f,p)
            home(c,l,t,cell,0); home(c,l+10*cell,t,cell,1); home(c,l,t+10*cell,cell,2); home(c,l+10*cell,t+10*cell,cell,3)
            for((i,pos) in track.withIndex()) {
                val x=l+pos[0]*cell; val y=t+pos[1]*cell
                p.color=Color.rgb(238,241,248); c.drawRect(x+1,y+1,x+cell-1,y+cell-1,p)
                if(i==0||i==13||i==26||i==39) { p.color=colors[i/13]; c.drawRect(x+2,y+2,x+cell-2,y+cell-2,p) }
            }
            for(i in 0..5) {
                lane(c,l+7*cell,t+(1+i)*cell,cell,colors[1]); lane(c,l+7*cell,t+(9+i)*cell,cell,colors[3])
                lane(c,l+(1+i)*cell,t+7*cell,cell,colors[0]); lane(c,l+(9+i)*cell,t+7*cell,cell,colors[2])
            }
            p.color=purple; c.drawRect(l+6*cell,t+6*cell,l+9*cell,t+9*cell,p)
            label(c,"HOME",l+7.5f*cell,t+7.7f*cell,cell*.55f,Color.WHITE,true)
            label(c,if(rolled) "DICE: "+dice+"  •  TAP TOKEN" else "ROLL THE DICE",w/2,t+15*cell+22,12f,Color.LTGRAY,true)
            button(c,"dice",if(rolled) "SELECT TOKEN" else "🎲  ROLL DICE",24f,height-78f,w-48,56f,purple)
            button(c,"back","EXIT",24f,height-140f,90f,42f)
            button(c,"voice","MIC",w-114f,height-140f,90f,42f)
        }
        private fun lane(c:Canvas,x:Float,y:Float,cell:Float,color:Int) { p.color=color; c.drawRect(x+1,y+1,x+cell-1,y+cell-1,p) }
        override fun onTouchEvent(e:MotionEvent):Boolean {
            if(e.action!=MotionEvent.ACTION_UP) return true
            val id=buttons.entries.firstOrNull { it.value.contains(e.x,e.y) }?.key ?: return true
            when(id) {
                "quick" -> { page="board"; turn=0; rolled=false }
                "online" -> page="online"
                "friends" -> page="friends"
                "voice" -> page="voice"
                "back" -> page="home"
                "dice" -> { if(!rolled) { dice=Random.nextInt(1,7); rolled=true } else { rolled=false; if(dice!=6) turn=(turn+1)%players } }
                "p2","p3","p4" -> players=id.substring(1).toInt()
                "opt0","opt1","opt2" -> { /* Online, friend and voice services require backend configuration. */ }
            }
            invalidate(); return true
        }
    }
}
