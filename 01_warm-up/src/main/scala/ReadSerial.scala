// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package readserial

import chisel3._
import chisel3.util._

// object SerialState extends ChiselEnum {
//   val IDLE, RECEIVE, END = Value
// }
object SerialState {
  val states = Enum(3)
  val IDLE = states(0)
  val RECEIVE = states(1)
  val END = states(2)
}

/** controller class */
class Controller extends Module{
  
  val io = IO(new Bundle {
    /* 
     * TODO: Define IO ports of a the component as stated in the documentation
     */
    val reset_n = Input(UInt(1.W))
    val rxd = Input(UInt(1.W))
    val cnt_s = Input(UInt(3.W))
    val cnt_en = Output(UInt(1.W))
    val valid = Output(Bool())
    })

  // internal variables
  /* 
   * TODO: Define internal variables (registers and/or wires), if needed
   */
  val state_reg = RegInit(SerialState.IDLE)

  io.cnt_en := 0.U
  io.valid  := false.B

  // Reset handling
  when(io.reset_n === 1.U){
    state_reg := SerialState.IDLE
  }.otherwise{

    switch(state_reg){
      is(SerialState.IDLE){
        when(io.rxd === 0.U){
          state_reg := SerialState.RECEIVE
        }
      }
      is(SerialState.RECEIVE){
        io.cnt_en := 1.U
        when(io.cnt_s === 7.U){
          state_reg := SerialState.END
        }
      }
      is(SerialState.END){
        io.valid := true.B
        when(io.rxd === 0.U){
          state_reg := SerialState.RECEIVE
        }.otherwise{
          state_reg := SerialState.IDLE
        }
      }
    }
  }

  // state machine
  /* 
   * TODO: Describe functionality if the controller as a state machine
   */

}


/** counter class */
class Counter extends Module{
  
  val io = IO(new Bundle {
    /* 
     * TODO: Define IO ports of a the component as stated in the documentation
     */
    val reset_n = Input(UInt(1.W)) 
    val cnt_en = Input(UInt(1.W))
    val cnt_s = Output(UInt(3.W))
    })

  // internal variables
  /* 
   * TODO: Define internal variables (registers and/or wires), if needed
   */
    val count_reg = RegInit(0.U(3.W))
    when(io.reset_n === 1.U){
      count_reg := 0.U
    }.elsewhen(io.cnt_en === 1.U){
      count_reg := count_reg + 1.U
    }

    io.cnt_s := count_reg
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
    val data = Output(UInt(8.W))
    val valid = Output(Bool())
    })

  // instanciation of modules
  /* 
   * TODO: Instanciate the modules that you need
   */
  val controller = Module(new Controller)
  val counter = Module(new Counter)
  val shiftRegister = Module(new ShiftRegister)

  // connections between modules
  /* 
   * TODO: connect the signals between the modules
   */
  controller.io.reset_n := io.reset_n
  controller.io.rxd := io.rxd
  controller.io.cnt_s := counter.io.cnt_s
  
  counter.io.reset_n := io.reset_n
  counter.io.cnt_en := controller.io.cnt_en  
    
  shiftRegister.io.rxd := io.rxd

  // global I/O 
  /* 
   * TODO: Describe output behaviour based on the input values and the internal signals
   */
  io.data := shiftRegister.io.data
  io.valid := controller.io.valid
}
