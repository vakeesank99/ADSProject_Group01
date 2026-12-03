// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package readserial

import chisel3._
import chisel3.util._


/** controller class */
class Controller extends Module{
  
  val io = IO(new Bundle {
    /* 
     * TODO: Define IO ports of a the component as stated in the documentation
     */
    val reset_n = Input(UInt(1.W))
    val rxd = Input(UInt(1.W))
    val cnt_s = Input(UInt(1.W))
    val cnt_en = Output(UInt(1.W))
    val valid = Output(UInt(1.W))
    })

  // internal variables
  /* 
   * TODO: Define internal variables (registers and/or wires), if needed
   */

  // state machine
  /* 
   * TODO: Describe functionality if the controller as a state machine
   */
  object STATE {
    val IDLE = 0.U(2.W)  
    val RUN  = 1.U(2.W)
    val DONE = 2.U(2.W)
  }

  val state = RegInit(STATE.IDLE)
  io.cnt_en := 0.U
  io.valid := 0.U
  when(io.reset_n === 1.U) {
    state := STATE.IDLE
  }.otherwise {
    switch(state) {
      is(STATE.IDLE) {
        io.valid := 0.U
        io.cnt_en := 0.U
        
        when(io.rxd === 0.U){
          state := STATE.RUN
        }.otherwise {
            state := STATE.IDLE
        }
      }
      is(STATE.RUN) {
        io.cnt_en := 1.U

        when(io.cnt_s === 1.U) {
          state := STATE.DONE
        }.otherwise {
            state := STATE.RUN
        }
      }
      is(STATE.DONE) {
        io.valid := 1.U
        io.cnt_en := 0.U
        
        when(io.rxd === 0.U){
          state := STATE.RUN
        }.otherwise {
            state := STATE.IDLE
        }
      }
    }
  }
}


/** counter class */
class Counter extends Module{
  
  val io = IO(new Bundle {
    /* 
     * TODO: Define IO ports of a the component as stated in the documentation
     */
    val reset_n = Input(UInt(1.W)) 
    val cnt_en = Input(UInt(1.W))
    val cnt_s = Output(UInt(1.W))
    })

  // internal variables
  /* 
   * TODO: Define internal variables (registers and/or wires), if needed
   */
    io.cnt_s := 0.U

    val count_reg = RegInit(0.U(3.W))
    when(io.reset_n === 1.U){
      count_reg := 0.U
    }.elsewhen(io.cnt_en === 1.U){
      count_reg := count_reg + 1.U
      when(count_reg === 7.U){
        io.cnt_s := 1.U
      }.otherwise {
        io.cnt_s := 0.U
      }
    }

  // state machine
  /* 
   * TODO: Describe functionality if the counter as a state machine
   */

}

/** shift register class */
class ShiftRegister extends Module{
  
  val io = IO(new Bundle {
    /* 
     * TODO: Define IO ports of a the component as stated in the documentation
     */
    val rxd = Input(UInt(1.W))
    val data = Output(UInt(8.W))
    })

  // internal variables
  /* 
   * TODO: Define internal variables (registers and/or wires), if needed
   */
    val shift_reg = RegInit(0.U(8.W))

    shift_reg := Cat(shift_reg(6, 0), io.rxd)

    io.data := shift_reg
  // functionality
  /* 
   * TODO: Describe functionality if the shift register
   */
}

/** 
  * The last warm-up task deals with a more complex component. Your goal is to design a serial receiver.
  * It scans an input line (“serial bus”) named rxd for serial transmissions of data bytes. A transmission 
  * begins with a start bit ‘0’ followed by 8 data bits. The most significant bit (MSB) is transmitted first. 
  * There is no parity bit and no stop bit. After the last data bit has been transferred a new transmission 
  * (beginning with a start bit, ‘0’) may immediately follow. If there is no new transmission the bus line 
  * goes high (‘1’, this is considered the “idle” bus signal). In this case the receiver waits until the next 
  * transmission begins. The outputs of the design are an 8-bit parallel data signal and a valid signal. 
  * The valid signal goes high (‘1’) for one clock cycle after the last serial bit has been transmitted, 
  * indicating that a new data byte is ready.
  */
class ReadSerial extends Module{
  
  val io = IO(new Bundle {
    /* 
     * TODO: Define IO ports of a the component as stated in the documentation
     */
    val reset_n = Input(UInt(1.W))
    val rxd = Input(UInt(1.W))
    val valid = Output(UInt(1.W))
    val data = Output(UInt(8.W))
    })


  // instanciation of modules
  /* 
   * TODO: Instanciate the modules that you need
   */
  val cntr = Module(new Controller)
  val coun = Module(new Counter)
  val shif = Module(new ShiftRegister)

  // connections between modules
  /* 
   * TODO: connect the signals between the modules
   */
  val cnt_en = Wire(UInt(1.W))
  val cnt_s = Wire(UInt(1.W))

  cntr.io.reset_n := io.reset_n
  cntr.io.rxd := io.rxd
  cntr.io.cnt_s := cnt_s
  cnt_en := cntr.io.cnt_en

  coun.io.reset_n := io.reset_n
  coun.io.cnt_en := cnt_en
  cnt_s := coun.io.cnt_s

  shif.io.rxd := io.rxd
  // global I/O 
  /* 
   * TODO: Describe output behaviour based on the input values and the internal signals
   */

  io.valid := cntr.io.valid 
  io.data := shif.io.data
}
