/*
 * Copyright (C) 2026 FeatJAR-Development-Team
 *
 * This file is part of FeatJAR-formula-analysis-kissat.
 *
 * formula-analysis-kissat is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3.0 of the License,
 * or (at your option) any later version.
 *
 * formula-analysis-kissat is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with formula-analysis-kissat. If not, see <https://www.gnu.org/licenses/>.
 *
 * See <https://github.com/FeatureIDE/FeatJAR-formula-analysis-kissat> for further information.
 */

package de.featjar.analysis.kissat.cli;

import java.util.ArrayList;
import java.util.List;

import de.featjar.analysis.IGetSolution;
import de.featjar.analysis.kissat.computation.ComputeGetSolutionKissat;
import de.featjar.base.computation.IComputation;
import de.featjar.base.data.Result;
import de.featjar.formula.assignment.Assignment;
import de.featjar.formula.assignment.BooleanAssignment;
import de.featjar.formula.assignment.conversion.ComputeBooleanClauseList;
import de.featjar.formula.structure.IFormula;

/** 
 * Extension for the {@link de.featjar.analysis.GetSolutionCommand} using the Kissat solver.
*/
public class GetSolutionKissat implements IGetSolution {
    public IComputation<List<Assignment>> getSolution(IComputation<IFormula> formula, int limit) {
        List<Assignment> solutionList = new ArrayList<>();
        return formula.map(ComputeBooleanClauseList::new)
            .map(ComputeGetSolutionKissat::new)
            .set(ComputeGetSolutionKissat.LIMIT, limit)
            .map(GetSolutionKissat.class, "assignment-conversion", list -> {
                    for (BooleanAssignment assignment : list) {
                        solutionList.add(list.getVariableMap().toAssignment(assignment).get());
                    }
                    return Result.of(solutionList);
                }
            );
    }

    public String getName() {
        return "Kissat";
    }
}
