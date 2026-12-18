/*
 * Copyright (C) 2026 FeatJAR-Development-Team
 *
 * This file is part of FeatJAR-formula-analysis-sat4j.
 *
 * formula-analysis-sat4j is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3.0 of the License,
 * or (at your option) any later version.
 *
 * formula-analysis-sat4j is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with formula-analysis-sat4j. If not, see <https://www.gnu.org/licenses/>.
 *
 * See <https://github.com/FeatureIDE/FeatJAR-formula-analysis-sat4j> for further information.
 */

package de.featjar.analysis.sat4j.cli;

import java.util.ArrayList;
import java.util.List;

import de.featjar.analysis.IGetSolution;
import de.featjar.analysis.sat4j.computation.ComputeSolutionsSAT4J;
import de.featjar.base.computation.IComputation;
import de.featjar.base.data.Result;
import de.featjar.formula.assignment.Assignment;
import de.featjar.formula.assignment.BooleanAssignment;
import de.featjar.formula.assignment.conversion.ComputeBooleanClauseList;
import de.featjar.formula.structure.IFormula;

/** 
 * Extension for the {@link de.featjar.analysis.GetSolutionCommand} using the SAT4J solver.
*/
public class GetSolutionSAT4J implements IGetSolution {
    public IComputation<List<Assignment>> getSolution(IComputation<IFormula> formula, int limit) {
        return formula.map(ComputeBooleanClauseList::new)
            .map(ComputeSolutionsSAT4J::new)
            .set(ComputeSolutionsSAT4J.LIMIT, limit)
            .map(GetSolutionSAT4J.class, "assignment-conversion", list -> {
                List<Assignment> solutionList = new ArrayList<>();
                for (BooleanAssignment booleanAssignment : list) {
                    solutionList.add(list.getVariableMap().toAssignment(booleanAssignment).get());
                }
                return Result.of(solutionList);
            });
    }

    public String getName() {
        return "SAT4J";
    }
}
