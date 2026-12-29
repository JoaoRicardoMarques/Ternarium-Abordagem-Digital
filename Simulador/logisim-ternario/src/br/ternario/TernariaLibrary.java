package br.ternario;

import com.cburch.logisim.tools.AddTool;
import com.cburch.logisim.tools.Library;
import com.cburch.logisim.tools.Tool;
import java.util.List;

/** Biblioteca de logica ternaria nao balanceada (niveis 0, 1, 2) para o Logisim-evolution. */
public class TernariaLibrary extends Library {
  private final List<Tool> tools =
      List.of(
          new AddTool(new InputPin()),
          new AddTool(new OutputPin()),
          new AddTool(new Constant()),
          new AddTool(new Distributor()),
          new AddTool(new PNotGate()),
          new AddTool(new NNotGate()),
          new AddTool(new SNotGate()),
          new AddTool(new BufferGate()),
          new AddTool(new AndGate()),
          new AddTool(new OrGate()),
          new AddTool(new NandGate()),
          new AddTool(new NorGate()),
          new AddTool(new XorGate()),
          new AddTool(new XnorGate()),
          new AddTool(new SumGate()),
          new AddTool(new ToBinary()),
          new AddTool(new FromBinary()));

  @Override
  public String getName() {
    return "Ternaria";
  }

  @Override
  public String getDisplayName() {
    return "Ternária";
  }

  @Override
  public List<? extends Tool> getTools() {
    return tools;
  }
}
