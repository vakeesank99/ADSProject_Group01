// ADS I Class Project
// Assignment 02: Arithmetic Logic Unit and UVM Testbench
//
// Chair of Electronic Design Automation, RPTU University Kaiserslautern-Landau
// File created on 09/21/2025 by Tharindu Samarakoon (gug75kex@rptu.de)
// File updated on 10/29/2025 by Tobias Jauch (tobias.jauch@rptu.de)

package Assignment02

import chisel3._
import chisel3.util._
import chisel3.experimental.ChiselEnum

//ToDo: define AluOp Enum
// object SerialState extends ChiselEnum {
//   val IDLE, RECEIVE, END = Value
// }
object ALUOp {
  val operation = Enum(12)
  val  ADD   = operation(0)
  val  SUB   = operation(1)
  val  AND   = operation(2)
  val  OR    = operation(3)
  val  XOR   = operation(4)
  val  SLL   = operation(5)
  val  SRL   = operation(6)
  val  SRA   = operation(7)
  val  SLT   = operation(8)
  val  SLTU  = operation(9)
  val  PASSB = operation(10)
  val  INVALID = operation(11)
}

class ALU extends Module {
  
  val io = IO(new Bundle {
    //ToDo: define IOs
    val operandA = Input(UInt(32.W))  
    val operandB = Input(UInt(32.W))  
    val operation = Input(UInt(4.W))  
    val aluResult = Output(UInt(32.W))  
  })
  
  //ToDo: implement ALU functionality according to the task specification
  // Reset handling
    io.aluResult := 0.U; //defalut value

    switch(io.operation){
      is(ALUOp.ADD){
        io.aluResult := io.operandA + io.operandB;
        }     
      is(ALUOp.SUB){
        io.aluResult := io.operandA - io.operandB;
        }
      is(ALUOp.AND){
        io.aluResult := io.operandA & io.operandB;
        }
      is(ALUOp.OR){
        io.aluResult := io.operandA | io.operandB;
        }
      is(ALUOp.XOR){
        io.aluResult := io.operandA ^ io.operandB;
        }
      is(ALUOp.SLL) {
        io.aluResult := io.operandA << io.operandB(4, 0)
      }
      is(ALUOp.SRL) {
        io.aluResult := io.operandA >> io.operandB(4, 0)
      }
      is(ALUOp.SRA) {
        io.aluResult := (io.operandA.asSInt >> io.operandB(4, 0)).asUInt
      }
      is(ALUOp.SLT) {
        io.aluResult := Mux(
          io.operandA.asSInt < io.operandB.asSInt,
          1.U(32.W),
          0.U(32.W)
        )
      }
      is(ALUOp.SLTU) {
        io.aluResult := Mux(
          io.operandA < io.operandB,
          1.U(32.W),
          0.U(32.W)
        )
      }
      is(ALUOp.PASSB){
        io.aluResult := io.operandB;
      }
    }
}
