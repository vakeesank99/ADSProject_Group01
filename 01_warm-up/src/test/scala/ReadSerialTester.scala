// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package readserial

import chisel3._
import chiseltest._
import org.scalatest.flatspec.AnyFlatSpec


/** 
  *read serial tester
  */
class ReadSerialTester extends AnyFlatSpec with ChiselScalatestTester {

  "ReadSerial" should "work" in {
    test(new ReadSerial).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>

        /*dut.io.rxd.poke(...)
         *dut.clock.step(...)
         *dut.io.valid.expect(...)
         *dut.io.data.expect("b11111111".U) 
         *...
         *TODO: Add your testcases here
         */
      // -------------------------
      // 1. Reset
      // -------------------------
      dut.io.reset_n.poke(1.U)
      dut.io.rxd.poke(1.U)
      dut.clock.step()
      dut.io.reset_n.poke(0.U)
      // -------------------------
      // 2. Send start bit
      // -------------------------
      dut.io.rxd.poke(0.U)
      dut.clock.step()
      // -------------------------
      // 3. Send 8 data bits
      // -------------------------
      val data = BigInt("B2", 16)
      for (i <- 7 to 0 by -1) {
        val bit = (data >> i) & 1
        dut.io.rxd.poke(bit.U)
        dut.clock.step()
      }
      // -------------------------
      // 4. Check received data
      // -------------------------
      dut.io.data.expect(data.U)
      // -------------------------
      // 5. Check valid signal
      // -------------------------
      dut.io.valid.expect(1.U)
      // -------------------------
      // 6. Return to idle
      // -------------------------
      dut.io.rxd.poke(1.U)
      dut.clock.step()
      dut.io.valid.expect(0.U)
        }
    } 
}

