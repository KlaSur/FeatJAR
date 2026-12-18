/*
 * Copyright (C) 2026 FeatJAR-Development-Team
 *
 * This file is part of FeatJAR-formula-analysis-javasmt.
 *
 * formula-analysis-javasmt is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3.0 of the License,
 * or (at your option) any later version.
 *
 * formula-analysis-javasmt is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with formula-analysis-javasmt. If not, see <https://www.gnu.org/licenses/>.
 *
 * See <https://github.com/FeatureIDE/FeatJAR-formula-analysis-javasmt> for further information.
 */
package de.featjar.analysis.javasmt.cli;

import java.util.ArrayList;
import java.util.List;

import org.sosy_lab.java_smt.SolverContextFactory.Solvers;

import de.featjar.analysis.IGetSolution;
import de.featjar.analysis.javasmt.computation.ComputeJavaSMTFormula;
import de.featjar.analysis.javasmt.computation.ComputeSolution;
import de.featjar.base.computation.IComputation;
import de.featjar.base.data.Result;
import de.featjar.formula.assignment.Assignment;
import de.featjar.formula.assignment.ValueAssignment;
import de.featjar.formula.structure.IFormula;

/** 
 * Extension for the {@link de.featjar.analysis.GetSolutionCommand} using the JavaSMT solver.
*/
public class GetSolutionJavaSMT implements IGetSolution {
     public IComputation<List<Assignment>> getSolution(IComputation<IFormula> formula, int limit) {
        List<Assignment> solutionList = new ArrayList<>();
        return formula.map(ComputeJavaSMTFormula::new)
            .set(ComputeJavaSMTFormula.SOLVER, Solvers.Z3)
            .map(ComputeSolution::new)
            .set(ComputeSolution.LIMIT, limit)
            .map(GetSolutionJavaSMT.class, "assignment-conversion", list -> {
                for (ValueAssignment assignment : list) {
                        solutionList.add(list.getVariableMap().toAssignment(assignment).get());
                    }
                    return Result.of(solutionList);
            });
    }

    public String getName() {
        return "JavaSMT";
    }
}
