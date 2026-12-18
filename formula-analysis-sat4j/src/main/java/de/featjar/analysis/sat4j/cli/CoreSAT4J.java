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

import de.featjar.analysis.ICore;
import de.featjar.analysis.sat4j.computation.ComputeCoreSAT4J;
import de.featjar.base.computation.IComputation;
import de.featjar.formula.assignment.Assignment;
import de.featjar.formula.assignment.conversion.ComputeBooleanClauseList;
import de.featjar.formula.structure.IFormula;

/** 
 * Extension for the {@link de.featjar.analysis.CoreCommand} using the SAT4J solver.
*/
public class CoreSAT4J implements ICore {
    public IComputation<Assignment> core(IComputation<IFormula> formula) {
        return formula.map(ComputeBooleanClauseList::new)
            .map(ComputeCoreSAT4J::new)
            .map(CoreSAT4J.class, "assignment-conversion", list -> list.getVariableMap().toAssignment(list.getFirst()));
    }

    public String getName() {
        return "SAT4J";
    }
}